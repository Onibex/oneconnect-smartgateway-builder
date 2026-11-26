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
import com.onibex.oneconnect.builder.app.rest.request.AskSapKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.request.AskSapRequest;
import com.onibex.oneconnect.builder.app.kubernetes.provider.AbstractKubeService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.AskSapDeploymentTemplate;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.AskSapLoadBalancerTemplate;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.AskSapServiceTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class KubeAskSapService extends AbstractKubeService {

    private static final Logger logger = LoggerFactory.getLogger(KubeAskSapService.class);

    @Value("${docker.image.version.asksap}")
    private String dockerImageVersionAskSap;

    @Value("${asksap.maxinstances:0}")
    private int maxInstances;

    private final KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;

    public KubeAskSapService(KubernetesProvider kubernetesProvider,
                             KubernetesInfrastructureConfig kubeConfig,
                             KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
        super(kubernetesProvider, kubeConfig);
        this.kubernetesWorkSpaceProperties = kubernetesWorkSpaceProperties;
    }

    public void sendAskSapTemplates(AskSapRequest askSapRequest,
                                    AskSapKafkaConfigurationRequest kafkaConfigRequest,
                                    String askSapId,
                                    String k8sSecretName,
                                    String deploymentType) {

        kubernetesProvider.processManifiest(new AskSapDeploymentTemplate(
                        dockerImageVersionAskSap,
                        askSapId,
                        askSapRequest,
                        kafkaConfigRequest,
                        k8sSecretName,
                        deploymentType,
                        kubernetesWorkSpaceProperties),
                getFullUrl(kubeConfig.getCreatedeploymentapi()));

        kubernetesProvider.processManifiest(new AskSapServiceTemplate(askSapId),
                getFullUrl(kubeConfig.getCreateServiceApi()));
    }

    public void deleteAskSapResources(String askSapId) {
        String deploymentName = askSapId + "-asksap";
        String serviceName = "asksap-" + askSapId;
        String loadBalancerName = "asksap-" + askSapId + "-loadbalancer";

        kubernetesProvider.deleteResource(deploymentName, getFullUrl(kubeConfig.getDeletedeploymentapi()));
        kubernetesProvider.deleteResource(serviceName, getFullUrl(kubeConfig.getDeleteserviceapi()));
        kubernetesProvider.deleteResource(loadBalancerName, getFullUrl(kubeConfig.getDeleteserviceapi()));
    }

    public void createLoadBalancer(String askSapId) {
        kubernetesProvider.processManifiest(new AskSapLoadBalancerTemplate(askSapId),
                getFullUrl(kubeConfig.getCreateServiceApi()));
    }

    public String getLoadBalancerAddress(String askSapId) {
        return awaitLoadBalancerAddress("asksap-" + askSapId + "-loadbalancer");
    }

    public void processIngress(String askSapId) {
        Gson gson = new Gson();
        String ingressUrl = getFullUrl(kubeConfig.getIngressApi());
        JsonElement ingress = gson.fromJson(kubernetesProvider.readOperationApi(ingressUrl), JsonObject.class);
        JsonObject jo = ingress.getAsJsonObject();
        addPathIngress(jo, askSapId);
        kubernetesProvider.putManifest(jo.toString(), ingressUrl);
    }

    public void addPathIngress(JsonObject jo, String askSapId) {
        JsonObject pathObject = new JsonObject();
        pathObject.addProperty("path", "/api/v1/ask-sap/" + askSapId + "/synchronous");
        pathObject.addProperty("pathType", "Prefix");
        JsonObject backend = new JsonObject();
        JsonObject service = new JsonObject();
        service.addProperty("name", "asksap-" + askSapId);
        JsonObject port = new JsonObject();
        port.addProperty("number", 8080);
        service.add("port", port);
        backend.add("service", service);
        pathObject.add("backend", backend);

        jo.getAsJsonObject("spec").getAsJsonArray("rules").get(0).getAsJsonObject()
                .getAsJsonObject("http").getAsJsonArray("paths").add(pathObject);
    }

    public int countAskSapDeployments() {
        JsonNode response = kubernetesProvider.listResources(getFullUrl(kubeConfig.getListdeploymentsapi()));
        int count = 0;

        if (response != null && response.has("items")) {
            JsonNode items = response.get("items");
            if (items.isArray()) {
                for (JsonNode item : items) {
                    String deploymentName = item.path("metadata").path("name").asText();
                    if (deploymentName != null && deploymentName.endsWith("-asksap")) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public void checkAskSapLimit() {
        if (maxInstances <= 0) {
            return;
        }

        int current = countAskSapDeployments();
        if (current >= maxInstances) {
            throw new IllegalStateException(
                    "AskSap max limit (" + maxInstances + ") has been reached. It is not possible to create more.");
        }
    }
}
