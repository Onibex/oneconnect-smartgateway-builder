/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.app.kubernetes.provider.AbstractKubeService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.WorkSpaceLoadBalancerTemplate;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.WorkSpaceServiceTemplate;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.WorkspaceDeploymentTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class KubeWorkSpaceService extends AbstractKubeService {

    private static final Logger logger = LoggerFactory.getLogger(KubeWorkSpaceService.class);

    @Value("${oneconnect.softtoken}")
    private String softtoken;

    @Value("${docker.image.version.producer}")
    private String dockerImageVersionProducer;

    @Value("${docker.image.version.consumer}")
    private String dockerImageVersionConsumer;

    private final KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;

    public KubeWorkSpaceService(KubernetesProvider kubernetesProvider,
                                KubernetesInfrastructureConfig kubeConfig,
                                KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
        super(kubernetesProvider, kubeConfig);
        this.kubernetesWorkSpaceProperties = kubernetesWorkSpaceProperties;
    }

    public void sendWorkSpacesTemplates(WorkspaceRequest workspaceRequest,
                                        WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest,
                                        String workspaceId,
                                        String k8sSecretName) {

        kubernetesProvider.processManifiest(new WorkspaceDeploymentTemplate(
                        "producer",
                        dockerImageVersionProducer,
                        workspaceId,
                        workspaceRequest,
                        workSpaceKafkaConfigurationRequest,
                        this.softtoken,
                        k8sSecretName,
                        kubernetesWorkSpaceProperties),
                getFullUrl(kubeConfig.getCreatedeploymentapi()));

        kubernetesProvider.processManifiest(new WorkspaceDeploymentTemplate(
                        "consumer",
                        dockerImageVersionConsumer,
                        workspaceId,
                        workspaceRequest,
                        workSpaceKafkaConfigurationRequest,
                        this.softtoken,
                        k8sSecretName,
                        kubernetesWorkSpaceProperties),
                getFullUrl(kubeConfig.getCreatedeploymentapi()));

        kubernetesProvider.processManifiest(new WorkSpaceServiceTemplate(workspaceId),
                getFullUrl(kubeConfig.getCreateServiceApi()));
    }

    public void deleteWorkspaceResources(String workspaceId) {
        String producerDeploymentName = workspaceId + "-producer";
        String consumerDeploymentName = workspaceId + "-consumer";
        String producerServiceName = "producer-" + workspaceId;
        String producerLoadBalancerName = "producer-" + workspaceId + "-loadbalancer";

        kubernetesProvider.deleteResource(producerDeploymentName, getFullUrl(kubeConfig.getDeletedeploymentapi()));
        kubernetesProvider.deleteResource(consumerDeploymentName, getFullUrl(kubeConfig.getDeletedeploymentapi()));
        kubernetesProvider.deleteResource(producerServiceName, getFullUrl(kubeConfig.getDeleteserviceapi()));
        kubernetesProvider.deleteResource(producerLoadBalancerName, getFullUrl(kubeConfig.getDeleteserviceapi()));
    }

    public void createLoadBalancer(String workspaceId) {
        kubernetesProvider.processManifiest(new WorkSpaceLoadBalancerTemplate(workspaceId),
                getFullUrl(kubeConfig.getCreateServiceApi()));
    }

    public String getLoadBalancerAddress(String workspaceId) {
        return awaitLoadBalancerAddress("producer-" + workspaceId + "-loadbalancer");
    }

    public void processIngress(String workspaceId) {
        Gson gson = new Gson();
        String ingressUrl = getFullUrl(kubeConfig.getIngressApi());
        JsonElement ingress = gson.fromJson(kubernetesProvider.readOperationApi(ingressUrl), JsonObject.class);
        JsonObject jo = ingress.getAsJsonObject();
        addPathIngress(jo, workspaceId);
        kubernetesProvider.putManifest(jo.toString(), ingressUrl);
    }

    public void addPathIngress(JsonObject jo, String workspaceId) {
        JsonObject pathObject = new JsonObject();
        pathObject.addProperty("path", "/api/v1/saplistener/" + workspaceId + "/synchronous");
        pathObject.addProperty("pathType", "Prefix");
        JsonObject backend = new JsonObject();
        JsonObject service = new JsonObject();
        service.addProperty("name", "producer-" + workspaceId);
        JsonObject port = new JsonObject();
        port.addProperty("number", 8080);
        service.add("port", port);
        backend.add("service", service);
        pathObject.add("backend", backend);

        jo.getAsJsonObject("spec").getAsJsonArray("rules").get(0).getAsJsonObject()
                .getAsJsonObject("http").getAsJsonArray("paths").add(pathObject);
    }

    public int countWorkspaceDeployments() {
        JsonNode response = kubernetesProvider.listResources(getFullUrl(kubeConfig.getListdeploymentsapi()));
        int count = 0;

        if (response != null && response.has("items")) {
            JsonNode items = response.get("items");
            if (items.isArray()) {
                for (JsonNode item : items) {
                    String deploymentName = item.path("metadata").path("name").asText();
                    if (deploymentName != null && deploymentName.endsWith("-producer")) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public void checkWorkspaceLimit() {
        int maxWorkspaces = kubernetesWorkSpaceProperties.getMaxWorkspaces();

        if (maxWorkspaces <= 0) {
            return;
        }

        int currentWorkspaces = countWorkspaceDeployments();
        if (currentWorkspaces >= maxWorkspaces) {
            String errorMessage = "Workspace Max limit (" + maxWorkspaces + ") has been reached. It is not possible to create more.";
            throw new IllegalStateException(errorMessage);
        }
    }
}