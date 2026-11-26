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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AkhqConfigService {

    private static final Logger logger = LoggerFactory.getLogger(AkhqConfigService.class);

    private final KubernetesProvider kubernetesProvider;
    private final ObjectMapper objectMapper;

    // Hardcoded namespaces and names based on the provided configuration
    private static final String NAMESPACE = "kafka";
    private static final String CONFIGMAP_NAME = "akhq-config";
    private static final String DEPLOYMENT_NAME = "akhq";
    private static final String CLUSTER_NAME = "kafka-server";

    public AkhqConfigService(KubernetesProvider kubernetesProvider) {
        this.kubernetesProvider = kubernetesProvider;
        this.objectMapper = new ObjectMapper();
    }

    public void registerConnectInAkhq(String workspaceId, String connectUrl) {
        try {
            logger.info("Registering Connect {} in AKHQ", workspaceId);
            updateAkhqConfigMap(workspaceId, connectUrl, false);
            triggerAkhqRestart();
        } catch (Exception e) {
            logger.error("Failed to register Connect in AKHQ config for workspace " + workspaceId, e);
        }
    }

    public void removeConnectFromAkhq(String workspaceId) {
        try {
            logger.info("Removing Connect {} from AKHQ", workspaceId);
            updateAkhqConfigMap(workspaceId, null, true);
            triggerAkhqRestart();
        } catch (Exception e) {
            logger.error("Failed to remove Connect from AKHQ config for workspace " + workspaceId, e);
        }
    }

    private void updateAkhqConfigMap(String workspaceId, String connectUrl, boolean isRemove) throws Exception {
        String url = String.format("https://kubernetes.default.svc/api/v1/namespaces/%s/configmaps/%s", NAMESPACE, CONFIGMAP_NAME);
        
        String cmJsonStr = kubernetesProvider.readOperationApi(url);
        if (cmJsonStr == null || cmJsonStr.isEmpty()) {
            throw new RuntimeException("ConfigMap not found or empty: " + url);
        }

        JsonNode cmJson = objectMapper.readTree(cmJsonStr);
        String appYmlStr = cmJson.path("data").path("application.yml").asText();

        if (appYmlStr == null || appYmlStr.isEmpty()) {
            throw new RuntimeException("application.yml not found in ConfigMap data");
        }

        // Parse YAML
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        Yaml yaml = new Yaml(options);
        Map<String, Object> yamlData = yaml.load(appYmlStr);

        // Navigate structure: akhq.connections.kafka-server.connect
        Map<String, Object> akhqNode = getOrCreateMap(yamlData, "akhq");
        Map<String, Object> connectionsNode = getOrCreateMap(akhqNode, "connections");
        Map<String, Object> kafkaServerNode = getOrCreateMap(connectionsNode, CLUSTER_NAME);
        
        List<Map<String, Object>> connects = (List<Map<String, Object>>) kafkaServerNode.get("connect");
        if (connects == null) {
            connects = new ArrayList<>();
            kafkaServerNode.put("connect", connects);
        }

        String connectName = "connect-" + workspaceId;
        
        // Remove existing if any
        connects.removeIf(c -> connectName.equals(c.get("name")));

        if (!isRemove) {
            // Add new connect
            Map<String, Object> newConnect = new HashMap<>();
            newConnect.put("name", connectName);
            newConnect.put("url", connectUrl);
            connects.add(newConnect);
        }

        // Serialize YAML back
        String updatedAppYmlStr = yaml.dump(yamlData);

        // Update JSON tree
        ((ObjectNode) cmJson.path("data")).put("application.yml", updatedAppYmlStr);

        // PUT back to K8s
        boolean success = kubernetesProvider.putManifest(objectMapper.writeValueAsString(cmJson), url);
        if (!success) {
            throw new RuntimeException("Failed to PUT updated ConfigMap to Kubernetes API");
        }
        logger.info("Successfully updated ConfigMap {}", CONFIGMAP_NAME);
    }

    private void triggerAkhqRestart() throws Exception {
        String url = String.format("https://kubernetes.default.svc/apis/apps/v1/namespaces/%s/deployments/%s", NAMESPACE, DEPLOYMENT_NAME);
        
        String depJsonStr = kubernetesProvider.readOperationApi(url);
        if (depJsonStr == null || depJsonStr.isEmpty()) {
            throw new RuntimeException("Deployment not found or empty: " + url);
        }

        JsonNode depJson = objectMapper.readTree(depJsonStr);
        
        // Add or update an annotation in spec.template.metadata.annotations to trigger a rolling update
        JsonNode templateMetadata = depJson.path("spec").path("template").path("metadata");
        if (templateMetadata.isMissingNode() || !templateMetadata.isObject()) {
            ((ObjectNode) depJson.path("spec").path("template")).set("metadata", objectMapper.createObjectNode());
            templateMetadata = depJson.path("spec").path("template").path("metadata");
        }

        JsonNode annotations = templateMetadata.path("annotations");
        if (annotations.isMissingNode() || !annotations.isObject()) {
            ((ObjectNode) templateMetadata).set("annotations", objectMapper.createObjectNode());
            annotations = templateMetadata.path("annotations");
        }

        ((ObjectNode) annotations).put("kubectl.kubernetes.io/restartedAt", Instant.now().toString());

        boolean success = kubernetesProvider.putManifest(objectMapper.writeValueAsString(depJson), url);
        if (!success) {
            throw new RuntimeException("Failed to PUT updated Deployment to Kubernetes API");
        }
        logger.info("Successfully triggered restart for Deployment {}", DEPLOYMENT_NAME);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getOrCreateMap(Map<String, Object> parent, String key) {
        Map<String, Object> child = (Map<String, Object>) parent.get(key);
        if (child == null) {
            child = new HashMap<>();
            parent.put(key, child);
        }
        return child;
    }
}
