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
import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.kubernetes.provider.AbstractKubeService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesKafkaConnectProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.KafkaSecretTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Service
public class KubeKafkaSecretService extends AbstractKubeService {

    private static final Logger logger = LoggerFactory.getLogger(KubeKafkaSecretService.class);
    private final KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;
    private final KubernetesKafkaConnectProperties kafkaConnectProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public KubeKafkaSecretService(KubernetesProvider kubernetesProvider,
                                  KubernetesInfrastructureConfig kubeConfig,
                                  KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties,
                                  KubernetesKafkaConnectProperties kafkaConnectProperties) {
        super(kubernetesProvider, kubeConfig);
        this.kubernetesWorkSpaceProperties = kubernetesWorkSpaceProperties;
        this.kafkaConnectProperties = kafkaConnectProperties;
    }

    public void createOrUpdateSecret(String k8sSecretName,
                                     String companyEmail,
                                     WorkSpaceKafkaConfigurationRequest kafkaConfig) {

        KafkaSecretTemplate template = new KafkaSecretTemplate(
                kubernetesWorkSpaceProperties.getNamespace(),
                k8sSecretName,
                companyEmail,
                kafkaConfig
        );

        kubernetesProvider.createOrReplaceManifest(
                template,
                getFullUrl(kubeConfig.getCreatesecretapi()),
                k8sSecretName
        );

        logger.info("Secret '{}' created/updated for user '{}'", k8sSecretName, companyEmail);
    }

    public void deleteSecret(String k8sSecretName) {
        kubernetesProvider.deleteResource(
                k8sSecretName,
                getFullUrl(kubeConfig.getDeletesecretapi())
        );
        logger.info("Secret '{}' deleted", k8sSecretName);
    }

    /**
     * True when the Kafka secret can be read from the workspace namespace. readOperationApi
     * returns null on any error (404 included), so "false" means missing or unreadable.
     */
    public boolean secretExists(String k8sSecretName) {
        String readUrl = getFullUrl("/api/v1/namespaces/" + resolveWorkspaceNamespace() + "/secrets/" + k8sSecretName);
        String secretJson = kubernetesProvider.readOperationApi(readUrl);
        return secretJson != null && !secretJson.isBlank();
    }

    /**
     * Copies the Kafka secret into the target namespace when Connect runs outside oneconnect.
     */
    public void ensureSecretInNamespace(String k8sSecretName, String companyEmail, String targetNamespace) {
        String sourceNamespace = resolveWorkspaceNamespace();
        if (sourceNamespace.equals(targetNamespace)) {
            return;
        }

        String readUrl = getFullUrl("/api/v1/namespaces/" + sourceNamespace + "/secrets/" + k8sSecretName);
        String secretJson = kubernetesProvider.readOperationApi(readUrl);
        if (secretJson == null || secretJson.isBlank()) {
            throw new IllegalStateException(
                    "Kafka secret '" + k8sSecretName + "' not found in namespace '" + sourceNamespace + "'");
        }

        Map<String, String> stringData = parseSecretStringData(secretJson);
        KafkaSecretTemplate template = new KafkaSecretTemplate(targetNamespace, k8sSecretName, companyEmail, stringData);

        kubernetesProvider.createOrReplaceManifest(
                template,
                getFullUrl(kafkaConnectProperties.getCreatesecretapi()),
                k8sSecretName
        );

        logger.info("Secret '{}' replicated from '{}' to '{}'", k8sSecretName, sourceNamespace, targetNamespace);
    }

    private String resolveWorkspaceNamespace() {
        String namespace = kubernetesWorkSpaceProperties.getNamespace();
        return (namespace == null || namespace.isBlank()) ? "oneconnect" : namespace;
    }

    private Map<String, String> parseSecretStringData(String secretJson) {
        Map<String, String> result = new HashMap<>();
        try {
            JsonNode root = objectMapper.readTree(secretJson);
            JsonNode stringDataNode = root.get("stringData");
            if (stringDataNode != null && stringDataNode.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> fields = stringDataNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    result.put(entry.getKey(), entry.getValue().asText());
                }
                return result;
            }

            JsonNode dataNode = root.get("data");
            if (dataNode != null && dataNode.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> fields = dataNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    String decoded = new String(Base64.getDecoder().decode(entry.getValue().asText()));
                    result.put(entry.getKey(), decoded);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Kafka secret from Kubernetes", e);
        }

        if (result.isEmpty()) {
            throw new IllegalStateException("Kafka secret has no data to replicate");
        }
        return result;
    }
}