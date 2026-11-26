/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.service;

import com.onibex.oneconnect.builder.app.kubernetes.provider.AbstractKubeService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesKafkaConnectProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.KafkaConnectDeploymentTemplate;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.KafkaConnectServiceTemplate;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectDeploymentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class KubeKafkaConnectService extends AbstractKubeService {

    private static final Logger logger = LoggerFactory.getLogger(KubeKafkaConnectService.class);
    private static final String KAFKA_CONNECT_IMAGE_REPOSITORY = "onibexenjoy/onibex-custom-sink-kafka-connectors";

    private final KubernetesKafkaConnectProperties kafkaConnectProperties;
    private final KubeKafkaSecretService kubeKafkaSecretService;
    private final String kafkaConnectImageVersion;

    public KubeKafkaConnectService(KubernetesProvider kubernetesProvider,
                                   KubernetesInfrastructureConfig kubeConfig,
                                   KubernetesKafkaConnectProperties kafkaConnectProperties,
                                   KubeKafkaSecretService kubeKafkaSecretService,
                                   @Value("${docker.image.version.kafkaconnect}") String kafkaConnectImageVersion) {
        super(kubernetesProvider, kubeConfig);
        this.kafkaConnectProperties = kafkaConnectProperties;
        this.kubeKafkaSecretService = kubeKafkaSecretService;
        this.kafkaConnectImageVersion = kafkaConnectImageVersion;
    }

    public void sendKafkaConnectTemplates(KafkaConnectDeploymentRequest request,
                                          String k8sSecretName,
                                          String companyEmail,
                                          String securityProtocol,
                                          String jaasConfig) {
        String resourceName = "connect-" + request.getWorkspaceId();
        String namespace = kafkaConnectProperties.getNamespace();

        kubeKafkaSecretService.ensureSecretInNamespace(k8sSecretName, companyEmail, namespace);

        kubernetesProvider.createOrReplaceManifest(new KafkaConnectDeploymentTemplate(
                        request.getWorkspaceId(),
                        k8sSecretName,
                        namespace,
                        KAFKA_CONNECT_IMAGE_REPOSITORY + ":" + kafkaConnectImageVersion,
                        request.getReplicas() != null ? request.getReplicas() : 1,
                        request.getKeyConverter(),
                        request.getValueConverter(),
                        request.getStorageReplicationFactor() != null ? request.getStorageReplicationFactor() : 1,
                        securityProtocol,
                        jaasConfig),
                getFullUrl(kafkaConnectProperties.getCreatedeploymentapi()), resourceName);

        kubernetesProvider.createOrReplaceManifest(
                new KafkaConnectServiceTemplate(request.getWorkspaceId(), namespace),
                getFullUrl(kafkaConnectProperties.getCreateServiceApi()), resourceName);

        logger.info("Kafka Connect resources deployed in namespace '{}' for workspace '{}'",
                namespace, request.getWorkspaceId());
    }

    public void deleteKafkaConnectResources(String workspaceId) {
        String resourceName = "connect-" + workspaceId;

        kubernetesProvider.deleteResource(resourceName, getFullUrl(kafkaConnectProperties.getDeletedeploymentapi()));
        kubernetesProvider.deleteResource(resourceName, getFullUrl(kafkaConnectProperties.getDeleteserviceapi()));
    }
}
