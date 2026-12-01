/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnectDeployment;
import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnector;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectDeploymentRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectorRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesKafkaConnectProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.AkhqConfigService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeKafkaConnectService;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectDeploymentRequest;
import com.onibex.oneconnect.builder.app.rest.response.KafkaConnectDeploymentResponse;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;

@Service
public class KafkaConnectDeploymentService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConnectDeploymentService.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final KafkaConnectDeploymentRepository repository;
    private final WorkspaceRepository workspaceRepository;
    private final KafkaSecretRepository kafkaSecretRepository;
    private final KafkaSecretService kafkaSecretService;
    private final KafkaConnectorRepository kafkaConnectorRepository;
    private final KubeKafkaConnectService kubeKafkaConnectService;
    private final AkhqConfigService akhqConfigService;
    private final KubernetesKafkaConnectProperties kafkaConnectProperties;
    private final KubernetesProvider kubernetesProvider;
    private final KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;

    public KafkaConnectDeploymentService(KafkaConnectDeploymentRepository repository,
                                         WorkspaceRepository workspaceRepository,
                                         KafkaSecretRepository kafkaSecretRepository,
                                         KafkaSecretService kafkaSecretService,
                                         KafkaConnectorRepository kafkaConnectorRepository,
                                         KubeKafkaConnectService kubeKafkaConnectService,
                                         AkhqConfigService akhqConfigService,
                                         KubernetesKafkaConnectProperties kafkaConnectProperties,
                                         KubernetesProvider kubernetesProvider,
                                         KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
        this.repository = repository;
        this.workspaceRepository = workspaceRepository;
        this.kafkaSecretRepository = kafkaSecretRepository;
        this.kafkaSecretService = kafkaSecretService;
        this.kafkaConnectorRepository = kafkaConnectorRepository;
        this.kubeKafkaConnectService = kubeKafkaConnectService;
        this.akhqConfigService = akhqConfigService;
        this.kafkaConnectProperties = kafkaConnectProperties;
        this.kubernetesProvider = kubernetesProvider;
        this.kubernetesWorkSpaceProperties = kubernetesWorkSpaceProperties;
    }

    @Transactional
    public KafkaConnectDeploymentResponse deployKafkaConnect(KafkaConnectDeploymentRequest request) {

        Workspace workspace = workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId());
        if (workspace == null) {
            throw new EntityNotFoundException("Workspace not found: " + request.getWorkspaceId());
        }

        KafkaSecret kafkaSecret = kafkaSecretRepository.findById(request.getKafkaSecretId())
                .orElseThrow(() -> new EntityNotFoundException("KafkaSecret not found: " + request.getKafkaSecretId()));

        if (!kafkaSecret.getCompanyEmail().equals(workspace.getCompanyEmail())) {
            throw new IllegalArgumentException("KafkaSecret does not belong to the workspace owner");
        }

        kafkaSecretService.requireSecretInCluster(kafkaSecret);

        // Read security protocol from K8s secret and translate to native Kafka value
        String namespace = kubernetesWorkSpaceProperties.getNamespace();
        if (namespace == null || namespace.isBlank()) namespace = "oneconnect";
        String securityProtocol = readAndTranslateSecurityProtocol(kafkaSecret.getK8sSecretName(), namespace);
        String jaasConfig = buildJaasConfig(kafkaSecret.getK8sSecretName(), namespace, securityProtocol);

        // Deploy to Kubernetes
        kubeKafkaConnectService.sendKafkaConnectTemplates(
                request,
                kafkaSecret.getK8sSecretName(),
                workspace.getCompanyEmail(),
                securityProtocol,
                jaasConfig);

        // Clean up any orphan connectors from a previous deployment for this workspace
        var orphanConnectors = kafkaConnectorRepository.findAllByWorkspaceId(request.getWorkspaceId());
        if (!orphanConnectors.isEmpty()) {
            logger.info("Cleaning up {} orphan connector(s) from previous deployment for workspace '{}'",
                    orphanConnectors.size(), request.getWorkspaceId());
            kafkaConnectorRepository.deleteAll(orphanConnectors);
        }

        // Save to Database (Idempotent: create or update)
        KafkaConnectDeployment deployment = repository.findByWorkspaceId(request.getWorkspaceId())
                .orElse(new KafkaConnectDeployment());
                
        deployment.setWorkspaceId(request.getWorkspaceId());
        deployment.setKafkaSecretId(request.getKafkaSecretId());
        deployment.setCompanyEmail(workspace.getCompanyEmail());
        deployment.setDeploymentName("connect-" + request.getWorkspaceId());
        
        String kafkaNamespace = kafkaConnectProperties.getNamespace();
        String serviceUrl = String.format("http://connect-%s.%s.svc.cluster.local:8083",
                request.getWorkspaceId(), kafkaNamespace);
        deployment.setServiceUrl(serviceUrl);
        
        deployment.setStatus("ACTIVE"); // We assume active right away or we could implement a health check later

        deployment = repository.save(deployment);

        // Notify AKHQ of the new Connect cluster
        akhqConfigService.registerConnectInAkhq(request.getWorkspaceId(), serviceUrl);

        return new KafkaConnectDeploymentResponse(deployment);
    }

    public KafkaConnectDeploymentResponse getDeploymentByWorkspaceId(String workspaceId) {
        KafkaConnectDeployment deployment = repository.findByWorkspaceId(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException("Kafka Connect Deployment not found for workspace: " + workspaceId));
        return new KafkaConnectDeploymentResponse(deployment);
    }

    @Transactional
    public void deleteDeployment(String id) {
        KafkaConnectDeployment deployment = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kafka Connect Deployment not found: " + id));

        String workspaceId = deployment.getWorkspaceId();

        // Delete all connectors associated with this workspace from the database
        var connectors = kafkaConnectorRepository.findAllByWorkspaceId(workspaceId);
        if (!connectors.isEmpty()) {
            logger.info("Deleting {} connector(s) associated with workspace '{}'", connectors.size(), workspaceId);
            kafkaConnectorRepository.deleteAll(connectors);
        }

        // Delete Kubernetes resources (Deployment, Service)
        kubeKafkaConnectService.deleteKafkaConnectResources(workspaceId);
        
        // Remove from AKHQ
        akhqConfigService.removeConnectFromAkhq(workspaceId);
        
        // Delete the deployment record itself
        repository.deleteById(id);
    }

    public String getServiceUrlForWorkspace(String workspaceId) {
        KafkaConnectDeployment deployment = repository.findByWorkspaceId(workspaceId)
                .orElseThrow(() -> new IllegalStateException("Kafka Connect Deployment not found for workspace: " + workspaceId));
        return deployment.getServiceUrl();
    }

    // ─── Security Protocol Helpers ────────────────────────────────────────────

    /**
     * Reads KAFKAPROPERTIES_SECURITYPROTOCOL from the K8s secret and translates
     * the app-level value to a native Kafka protocol:
     *   NO_SECURITY  → PLAINTEXT
     *   PLAINTEXT    → SASL_PLAINTEXT
     *   SASL_SSL     → SASL_SSL
     *
     * The original secret field is NOT modified, so producers/consumers keep working.
     */
    private String readAndTranslateSecurityProtocol(String k8sSecretName, String namespace) {
        try {
            String url = String.format(
                    "https://kubernetes.default.svc/api/v1/namespaces/%s/secrets/%s",
                    namespace, k8sSecretName);
            String secretJson = kubernetesProvider.readOperationApi(url);
            if (secretJson == null || secretJson.isBlank()) {
                logger.warn("Secret '{}' not found in namespace '{}', defaulting to PLAINTEXT", k8sSecretName, namespace);
                return "PLAINTEXT";
            }

            JsonNode root = OBJECT_MAPPER.readTree(secretJson);
            JsonNode dataNode = root.path("data").path("KAFKAPROPERTIES_SECURITYPROTOCOL");
            if (dataNode.isMissingNode() || dataNode.isNull()) {
                return "PLAINTEXT";
            }

            String rawValue = new String(Base64.getDecoder().decode(dataNode.asText())).trim();
            return translateToKafkaProtocol(rawValue);

        } catch (Exception e) {
            logger.error("Failed to read security protocol from secret '{}', defaulting to PLAINTEXT", k8sSecretName, e);
            return "PLAINTEXT";
        }
    }

    /**
     * Builds the full JAAS config string for SASL-based protocols by reading
     * SASLUSER and SASLPASSWORD from the K8s secret.
     * Returns an empty string for non-SASL protocols.
     */
    private String buildJaasConfig(String k8sSecretName, String namespace, String kafkaProtocol) {
        if (!kafkaProtocol.startsWith("SASL_")) return "";

        try {
            String url = String.format(
                    "https://kubernetes.default.svc/api/v1/namespaces/%s/secrets/%s",
                    namespace, k8sSecretName);
            String secretJson = kubernetesProvider.readOperationApi(url);
            if (secretJson == null || secretJson.isBlank()) return "";

            JsonNode data = OBJECT_MAPPER.readTree(secretJson).path("data");

            String user = decodeSecretField(data, "KAFKAPROPERTIES_SASLUSER");
            String password = decodeSecretField(data, "KAFKAPROPERTIES_SASLPASSWORD");

            return String.format(
                    "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
                    user, password);

        } catch (Exception e) {
            logger.error("Failed to build JAAS config from secret '{}': {}", k8sSecretName, e.getMessage());
            return "";
        }
    }

    private String decodeSecretField(JsonNode dataNode, String fieldName) {
        JsonNode field = dataNode.path(fieldName);
        if (field.isMissingNode() || field.isNull() || field.asText().isBlank()) return "";
        try {
            return new String(Base64.getDecoder().decode(field.asText())).trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Translates app-level security protocol values to native Kafka protocol values.
     */
    private String translateToKafkaProtocol(String appProtocol) {
        if (appProtocol == null) return "PLAINTEXT";
        switch (appProtocol.toUpperCase()) {
            case "NO_SECURITY": return "PLAINTEXT";
            case "PLAINTEXT":   return "SASL_PLAINTEXT";
            case "SASL_SSL":    return "SASL_SSL";
            default:
                logger.warn("Unknown security protocol '{}', defaulting to PLAINTEXT", appProtocol);
                return "PLAINTEXT";
        }
    }
}
