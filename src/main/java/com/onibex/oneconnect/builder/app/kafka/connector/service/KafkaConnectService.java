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
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectorRequest;
import com.onibex.oneconnect.builder.app.rest.response.KafkaConnectorResponse;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class KafkaConnectService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConnectService.class);

    // Sentinel Kafka Connect returns instead of the real value for configs declared as Type.PASSWORD.
    private static final String KAFKA_CONNECT_HIDDEN_VALUE = "[hidden]";

    // Properties we inject ourselves from the workspace's Kafka credentials (see enrichConfigWithSecretData).
    // These must never be echoed back to the frontend - they're our own platform's Kafka cluster
    // credentials, not something tied to (or editable on) the connector's own form.
    private static final Set<String> PLATFORM_INJECTED_KEYS = Set.of(
            "confluent.topic.bootstrap.servers",
            "confluent.topic.security.protocol",
            "confluent.topic.sasl.mechanism",
            "confluent.topic.sasl.jaas.config",
            "key.converter.schema.registry.url",
            "key.converter.schema.registry.basic.auth.user.info",
            "key.converter.schema.registry.basic.auth.credentials.source",
            "value.converter.schema.registry.url",
            "value.converter.schema.registry.basic.auth.user.info",
            "value.converter.schema.registry.basic.auth.credentials.source"
    );

    private final KafkaConnectorRepository kafkaConnectorRepository;
    private final KafkaSecretRepository kafkaSecretRepository;
    private final KafkaSecretService kafkaSecretService;
    private final WorkspaceRepository workspaceRepository;
    private final KubernetesProvider kubernetesProvider;
    private final KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private final KafkaConnectDeploymentRepository kafkaConnectDeploymentRepository;

    @Autowired
    public KafkaConnectService(KafkaConnectorRepository kafkaConnectorRepository,
                               KafkaSecretRepository kafkaSecretRepository,
                               KafkaSecretService kafkaSecretService,
                               WorkspaceRepository workspaceRepository,
                               KubernetesProvider kubernetesProvider,
                               KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties,
                               KafkaConnectDeploymentRepository kafkaConnectDeploymentRepository) {
        this.kafkaConnectorRepository = kafkaConnectorRepository;
        this.kafkaSecretRepository = kafkaSecretRepository;
        this.kafkaSecretService = kafkaSecretService;
        this.workspaceRepository = workspaceRepository;
        this.kubernetesProvider = kubernetesProvider;
        this.kubernetesWorkSpaceProperties = kubernetesWorkSpaceProperties;
        this.kafkaConnectDeploymentRepository = kafkaConnectDeploymentRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public KafkaConnectorResponse createConnector(KafkaConnectorRequest request) {

        if (kafkaConnectorRepository.existsByConnectorName(request.getConnectorName())) {
            throw new IllegalArgumentException("Connector with name '" + request.getConnectorName() + "' already exists");
        }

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

        Map<String, String> secretData = getSecretDataFromKubernetes(request.getKafkaSecretId());

        Map<String, Object> enrichedConfig = enrichConfigWithSecretData(request.getConfig(), secretData);

        Map<String, Object> connectorPayload = new HashMap<>();
        connectorPayload.put("name", request.getConnectorName());
        connectorPayload.put("config", enrichedConfig);

        KafkaConnectDeployment deployment = kafkaConnectDeploymentRepository.findByWorkspaceId(request.getWorkspaceId())
                .orElseThrow(() -> new IllegalStateException("Kafka Connect Deployment not found for workspace: " + request.getWorkspaceId() + ". Please create it first."));

        sendToKafkaConnect(connectorPayload, deployment.getServiceUrl());

        KafkaConnector connector = new KafkaConnector();
        connector.setConnectorName(request.getConnectorName());
        connector.setWorkspaceId(request.getWorkspaceId());
        connector.setKafkaSecretId(request.getKafkaSecretId());
        connector.setCompanyEmail(workspace.getCompanyEmail());

        connector.setConnectorClass((String) enrichedConfig.get("connector.class"));
        connector.setTasksMax((String) enrichedConfig.get("tasks.max"));
        connector.setConnectorVariant(request.getConnectorVariant());

        if (enrichedConfig.containsKey("topics.regex")) {
            connector.setTopicsRegex((String) enrichedConfig.get("topics.regex"));
        }
        if (enrichedConfig.containsKey("topics")) {
            connector.setTopics((String) enrichedConfig.get("topics"));
        }

        connector = kafkaConnectorRepository.save(connector);

        KafkaConnectorResponse response = new KafkaConnectorResponse(connector, kafkaSecret.getSecretName());
        response.setConfig(stripPlatformInjectedKeys(request.getConfig()));
        return response;
    }

    @Transactional
    public void deleteConnector(String connectorId) {
        KafkaConnector connector = kafkaConnectorRepository.findById(connectorId)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found: " + connectorId));

        KafkaConnectDeployment deployment = kafkaConnectDeploymentRepository.findByWorkspaceId(connector.getWorkspaceId())
                .orElseThrow(() -> new IllegalStateException("Kafka Connect Deployment not found for workspace: " + connector.getWorkspaceId() + ". Please create it first."));

        deleteConnectorFromKafkaConnect(connector.getConnectorName(), deployment.getServiceUrl());

        kafkaConnectorRepository.deleteById(connectorId);
    }

    public void restartConnector(String connectorId) {
        KafkaConnector connector = kafkaConnectorRepository.findById(connectorId)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found: " + connectorId));

        KafkaConnectDeployment deployment = kafkaConnectDeploymentRepository.findByWorkspaceId(connector.getWorkspaceId())
                .orElseThrow(() -> new IllegalStateException("Kafka Connect Deployment not found for workspace: " + connector.getWorkspaceId() + ". Please create it first."));

        restartConnectorFromKafkaConnect(connector.getConnectorName(), deployment.getServiceUrl());
    }

    // Note: these two list endpoints intentionally do NOT fetch each connector's live config from
    // Kafka Connect - doing that per row (multiplied by the frontend's polling) was hammering the
    // Kafka Connect cluster. The connectorVariant field (persisted, cheap) covers what the list UI
    // needs to tell apart connectors sharing a connector.class. Full config is only fetched in
    // getConnectorById, i.e. when the user actually opens a connector to view/edit it.
    public List<KafkaConnectorResponse> getConnectorsByWorkspaceId(String workspaceId) {
        List<KafkaConnector> connectors = kafkaConnectorRepository.findAllByWorkspaceId(workspaceId);

        return connectors.stream().map(connector -> {
            String secretName = kafkaSecretRepository.findById(connector.getKafkaSecretId())
                    .map(KafkaSecret::getSecretName)
                    .orElse(null);
            return new KafkaConnectorResponse(connector, secretName);
        }).collect(Collectors.toList());
    }

    public List<KafkaConnectorResponse> getConnectorsByCompanyEmail(String companyEmail) {
        List<KafkaConnector> connectors = kafkaConnectorRepository.findAllByCompanyEmail(companyEmail);

        return connectors.stream().map(connector -> {
            String secretName = kafkaSecretRepository.findById(connector.getKafkaSecretId())
                    .map(KafkaSecret::getSecretName)
                    .orElse(null);
            return new KafkaConnectorResponse(connector, secretName);
        }).collect(Collectors.toList());
    }

    public KafkaConnectorResponse getConnectorById(String id) {
        KafkaConnector connector = kafkaConnectorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found: " + id));

        String secretName = kafkaSecretRepository.findById(connector.getKafkaSecretId())
                .map(KafkaSecret::getSecretName)
                .orElse(null);

        KafkaConnectorResponse response = new KafkaConnectorResponse(connector, secretName);
        response.setConfig(fetchDisplayConfig(connector));
        return response;
    }

    /**
     * Fetches the connector's real, live configuration straight from Kafka Connect (instead of
     * a local copy) so editing a connector doesn't require retyping every field. Platform-injected
     * properties (our own Kafka cluster credentials) are stripped before this ever reaches the frontend.
     */
    private Map<String, Object> fetchDisplayConfig(KafkaConnector connector) {
        Optional<KafkaConnectDeployment> deployment = kafkaConnectDeploymentRepository.findByWorkspaceId(connector.getWorkspaceId());
        if (deployment.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Object> liveConfig = getLiveConnectorConfig(connector.getConnectorName(), deployment.get().getServiceUrl());
        return stripPlatformInjectedKeys(liveConfig);
    }

    private Map<String, Object> stripPlatformInjectedKeys(Map<String, Object> config) {
        Map<String, Object> result = new HashMap<>();
        if (config == null) {
            return result;
        }
        for (Map.Entry<String, Object> entry : config.entrySet()) {
            if (!PLATFORM_INJECTED_KEYS.contains(entry.getKey())) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    private Map<String, Object> getLiveConnectorConfig(String connectorName, String serviceUrl) {
        String url = serviceUrl + "/connectors/" + connectorName + "/config";
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return objectMapper.readValue(response.getBody(), Map.class);
        } catch (Exception e) {
            logger.warn("Could not fetch live config for connector '{}' to preserve sensitive fields", connectorName, e);
            return Collections.emptyMap();
        }
    }

    private Map<String, String> getSecretDataFromKubernetes(String kafkaSecretId) {
        KafkaSecret kafkaSecret = kafkaSecretRepository.findById(kafkaSecretId)
                .orElseThrow(() -> new EntityNotFoundException("KafkaSecret not found: " + kafkaSecretId));

        String k8sSecretName = kafkaSecret.getK8sSecretName();

        // TEMPORAL: Hardcodear el namespace para confirmar que es el problema
        String namespace = kubernetesWorkSpaceProperties.getNamespace();
        logger.info(">>> DEBUG: namespace from properties: {}", namespace);

        if (namespace == null) {
            logger.warn(">>> DEBUG: namespace is NULL, using hardcoded 'oneconnect'");
            namespace = "oneconnect";  // ← Temporal
        }

        String url = String.format("https://kubernetes.default.svc/api/v1/namespaces/%s/secrets/%s",
                namespace, k8sSecretName);

        logger.info(">>> DEBUG: URL construida: {}", url);

        try {
            String response = kubernetesProvider.readOperationApi(url);
            return parseSecretData(response);
        } catch (Exception e) {
            logger.error("Error reading secret from Kubernetes: {}", k8sSecretName, e);
            throw new RuntimeException("Failed to read secret from Kubernetes", e);
        }
    }

    private Map<String, String> parseSecretData(String secretJson) {
        Map<String, String> decodedData = new HashMap<>();

        try {
            JsonNode root = objectMapper.readTree(secretJson);
            JsonNode dataNode = root.get("data");

            if (dataNode != null && dataNode.isObject()) {
                dataNode.fields().forEachRemaining(entry -> {
                    String key = entry.getKey();
                    String base64Value = entry.getValue().asText();
                    String decodedValue = new String(Base64.getDecoder().decode(base64Value));
                    decodedData.put(key, decodedValue);
                });
            }
        } catch (Exception e) {
            logger.error("Error parsing secret data", e);
            throw new RuntimeException("Failed to parse secret data", e);
        }

        return decodedData;
    }

    private Map<String, Object> enrichConfigWithSecretData(Map<String, Object> config, Map<String, String> secretData) {
        Map<String, Object> enrichedConfig = new HashMap<>(config);

        String bootstrapServer = secretData.get("KAFKAPROPERTIES_BOOTSTRAPADDRESS");
        String apiKey = secretData.get("KAFKAPROPERTIES_SASLUSER");
        String apiPassword = secretData.get("KAFKAPROPERTIES_SASLPASSWORD");
        String schemaRegistryUrl = secretData.get("KAFKAPROPERTIES_SCHEMAREGISTRYURL");
        String schemaRegistryPassword = secretData.get("KAFKAPROPERTIES_SCHEMAPASSWORD");

        if (bootstrapServer != null) {
            enrichedConfig.put("confluent.topic.bootstrap.servers", bootstrapServer);
        }

        enrichedConfig.put("confluent.topic.security.protocol", "SASL_SSL");
        enrichedConfig.put("confluent.topic.sasl.mechanism", "PLAIN");

        if (apiKey != null && apiPassword != null) {
            String jaasConfig = String.format(
                    "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
                    apiKey, apiPassword
            );
            enrichedConfig.put("confluent.topic.sasl.jaas.config", jaasConfig);
        }

        boolean hasSchemaRegistry = schemaRegistryUrl != null &&
                !schemaRegistryUrl.trim().isEmpty() &&
                !schemaRegistryUrl.equalsIgnoreCase("null");

        boolean hasSchemaCredentials = schemaRegistryPassword != null &&
                !schemaRegistryPassword.trim().isEmpty() &&
                !schemaRegistryPassword.equalsIgnoreCase("null") &&
                !schemaRegistryPassword.equals(":");

        if (hasSchemaRegistry) {
            enrichedConfig.put("key.converter.schema.registry.url", schemaRegistryUrl);
            enrichedConfig.put("value.converter.schema.registry.url", schemaRegistryUrl);

            if (hasSchemaCredentials) {
                enrichedConfig.put("key.converter.schema.registry.basic.auth.user.info", schemaRegistryPassword);
                enrichedConfig.put("key.converter.schema.registry.basic.auth.credentials.source", "USER_INFO");

                enrichedConfig.put("value.converter.schema.registry.basic.auth.user.info", schemaRegistryPassword);
                enrichedConfig.put("value.converter.schema.registry.basic.auth.credentials.source", "USER_INFO");
            } else {
                enrichedConfig.put("key.converter.schema.registry.basic.auth.credentials.source", "NONE");
                enrichedConfig.put("value.converter.schema.registry.basic.auth.credentials.source", "NONE");

                enrichedConfig.remove("key.converter.schema.registry.basic.auth.user.info");
                enrichedConfig.remove("value.converter.schema.registry.basic.auth.user.info");
            }
        } else {
            String[] propertiesToRemove = {
                    "key.converter.schema.registry.url",
                    "key.converter.schema.registry.basic.auth.user.info",
                    "key.converter.schema.registry.basic.auth.credentials.source",
                    "value.converter.schema.registry.url",
                    "value.converter.schema.registry.basic.auth.user.info",
                    "value.converter.schema.registry.basic.auth.credentials.source"
            };
            for (String prop : propertiesToRemove) {
                enrichedConfig.remove(prop);
            }
        }

        return enrichedConfig;
    }

    private void sendToKafkaConnect(Map<String, Object> connectorPayload, String serviceUrl) {
        String url = serviceUrl + "/connectors";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(connectorPayload, headers);

        int maxRetries = 5;
        int retryDelayMs = 5000;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                logger.info("Connector created successfully on attempt {}: {}", attempt, response.getBody());
                return;

            } catch (HttpStatusCodeException e) {
                int statusCode = e.getStatusCode().value();
                String responseBody = e.getResponseBodyAsString();

                // If it's a rebalance 500 or any non-4xx client error, we want to retry.
                // 4xx client errors (like 400 Bad Request, 409 Conflict) should not be retried, except 408 (timeout) or 429 (rate limit).
                if (statusCode >= 400 && statusCode < 500 && statusCode != 408 && statusCode != 429) {
                    logger.error("Client error creating connector: {}", responseBody, e);
                    throw new RuntimeException("Failed to create connector: " + responseBody, e);
                }

                if (attempt < maxRetries) {
                    logger.warn("HTTP error {} creating connector (attempt {}/{}). Retrying in {}ms...",
                            statusCode, attempt, maxRetries, retryDelayMs);
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                } else {
                    logger.error("Max retries reached. Error creating connector: {}", responseBody, e);
                    throw new RuntimeException("Kafka Connect error: " + responseBody, e);
                }

            } catch (Exception e) {
                if (attempt < maxRetries) {
                    logger.warn("Unexpected error or timeout creating connector (attempt {}/{}). Retrying in {}ms...",
                            attempt, maxRetries, retryDelayMs, e);
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                } else {
                    logger.error("Max retries reached. Unexpected error creating connector", e);
                    throw new RuntimeException("Failed to create connector: " + e.getMessage(), e);
                }
            }
        }
    }

    private void deleteConnectorFromKafkaConnect(String connectorName, String serviceUrl) {
        String url = serviceUrl + "/connectors/" + connectorName;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);

            logger.info("Connector deleted from Kafka Connect: {}", connectorName);
        } catch (HttpClientErrorException.NotFound e) {
            logger.warn("Connector '{}' not found in Kafka Connect (404). Already deleted?", connectorName);
        } catch (Exception e) {
            logger.error("Error deleting connector from Kafka Connect: {}", connectorName, e);
            throw new RuntimeException("Failed to delete connector from Kafka Connect: " + e.getMessage(), e);
        }
    }

    private void restartConnectorFromKafkaConnect(String connectorName, String serviceUrl) {
        String url = serviceUrl + "/connectors/" + connectorName + "/restart?includeTasks=true";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);

            logger.info("Connector restarted successfully: {}", connectorName);
        } catch (HttpClientErrorException.NotFound e) {
            logger.warn("Connector '{}' not found in Kafka Connect cluster (404).", connectorName);
            throw new EntityNotFoundException("Connector '" + connectorName + "' does not exist in Kafka Connect.");
        } catch (Exception e) {
            logger.error("Error/Timeout trying to restart connector: {}", connectorName, e);
            throw new RuntimeException("Failed to restart connector due to communication error: " + e.getMessage(), e);
        }
    }

    public String getConnectorStatus(String connectorName) {
        KafkaConnector connector = kafkaConnectorRepository.findByConnectorName(connectorName)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found: " + connectorName));
                
        KafkaConnectDeployment deployment = kafkaConnectDeploymentRepository.findByWorkspaceId(connector.getWorkspaceId())
                .orElseThrow(() -> new IllegalStateException("Kafka Connect Deployment not found for workspace: " + connector.getWorkspaceId() + ". Please create it first."));

        String url = deployment.getServiceUrl() + "/connectors/" + connectorName + "/status";

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error getting connector status: {}", connectorName, e);
            throw new RuntimeException("Failed to get connector status: " + e.getMessage(), e);
        }
    }

    @Transactional
    public KafkaConnectorResponse updateConnector(String connectorId, KafkaConnectorRequest request) {

        KafkaConnector existingConnector = kafkaConnectorRepository.findById(connectorId)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found: " + connectorId));

        if (!existingConnector.getWorkspaceId().equals(request.getWorkspaceId())) {
            throw new IllegalArgumentException("Cannot change workspace of a connector");
        }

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

        Map<String, String> secretData = getSecretDataFromKubernetes(request.getKafkaSecretId());

        KafkaConnectDeployment deployment = kafkaConnectDeploymentRepository.findByWorkspaceId(request.getWorkspaceId())
                .orElseThrow(() -> new IllegalStateException("Kafka Connect Deployment not found for workspace: " + request.getWorkspaceId() + ". Please create it first."));

        // The edit form is pre-filled with the connector's real live config, so normally every
        // field already carries its real value. The one exception is a config Kafka Connect itself
        // masks (Type.PASSWORD) - it comes back as "[hidden]" and must never be resubmitted verbatim.
        Map<String, Object> cleanedConfig = dropHiddenValues(request.getConfig(), existingConnector.getConnectorName());

        Map<String, Object> enrichedConfig = enrichConfigWithSecretData(cleanedConfig, secretData);

        Map<String, Object> connectorPayload = new HashMap<>();
        connectorPayload.put("name", existingConnector.getConnectorName());
        connectorPayload.put("config", enrichedConfig);

        updateConnectorInKafkaConnect(existingConnector.getConnectorName(), enrichedConfig, deployment.getServiceUrl());

        existingConnector.setKafkaSecretId(request.getKafkaSecretId());
        existingConnector.setConnectorClass((String) enrichedConfig.get("connector.class"));
        existingConnector.setTasksMax((String) enrichedConfig.get("tasks.max"));
        // Connector type isn't editable, so keep whatever variant is already stored unless the
        // frontend actually sends one (it always echoes back editingConfig.connectorVariant).
        if (request.getConnectorVariant() != null) {
            existingConnector.setConnectorVariant(request.getConnectorVariant());
        }

        if (enrichedConfig.containsKey("topics.regex")) {
            existingConnector.setTopicsRegex((String) enrichedConfig.get("topics.regex"));
        } else {
            existingConnector.setTopicsRegex(null);
        }

        if (enrichedConfig.containsKey("topics")) {
            existingConnector.setTopics((String) enrichedConfig.get("topics"));
        } else {
            existingConnector.setTopics(null);
        }

        existingConnector = kafkaConnectorRepository.save(existingConnector);

        KafkaConnectorResponse response = new KafkaConnectorResponse(existingConnector, kafkaSecret.getSecretName());
        response.setConfig(stripPlatformInjectedKeys(cleanedConfig));
        return response;
    }

    private Map<String, Object> dropHiddenValues(Map<String, Object> incomingConfig, String connectorName) {
        Map<String, Object> cleaned = new HashMap<>(incomingConfig != null ? incomingConfig : Collections.emptyMap());
        Iterator<Map.Entry<String, Object>> iterator = cleaned.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            if (KAFKA_CONNECT_HIDDEN_VALUE.equals(entry.getValue())) {
                logger.warn("Config '{}' for connector '{}' was submitted as Kafka Connect's masked placeholder; " +
                        "dropping it from the update instead of resubmitting it verbatim.", entry.getKey(), connectorName);
                iterator.remove();
            }
        }
        return cleaned;
    }

    private void updateConnectorInKafkaConnect(String connectorName, Map<String, Object> config, String serviceUrl) {
        String url = serviceUrl + "/connectors/" + connectorName + "/config";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(config, headers);

        int maxRetries = 5;
        int retryDelayMs = 5000;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                ResponseEntity<String> response = restTemplate.exchange(
                        url,
                        HttpMethod.PUT,
                        request,
                        String.class
                );
                logger.info("Connector updated successfully on attempt {}: {}", attempt, response.getBody());
                return;

            } catch (HttpStatusCodeException e) {
                int statusCode = e.getStatusCode().value();
                String responseBody = e.getResponseBodyAsString();

                // If it's a rebalance 500 or any non-4xx client error, we want to retry.
                // 4xx client errors (like 400 Bad Request, 409 Conflict) should not be retried, except 408 (timeout) or 429 (rate limit).
                if (statusCode >= 400 && statusCode < 500 && statusCode != 408 && statusCode != 429) {
                    logger.error("Client error updating connector: {}", responseBody, e);
                    throw new RuntimeException("Failed to update connector: " + responseBody, e);
                }

                if (attempt < maxRetries) {
                    logger.warn("HTTP error {} updating connector (attempt {}/{}). Retrying in {}ms...",
                            statusCode, attempt, maxRetries, retryDelayMs);
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                } else {
                    logger.error("Max retries reached. Error updating connector: {}", responseBody, e);
                    throw new RuntimeException("Kafka Connect error: " + responseBody, e);
                }

            } catch (Exception e) {
                if (attempt < maxRetries) {
                    logger.warn("Unexpected error or timeout updating connector (attempt {}/{}). Retrying in {}ms...",
                            attempt, maxRetries, retryDelayMs, e);
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                } else {
                    logger.error("Max retries reached. Unexpected error updating connector", e);
                    throw new RuntimeException("Failed to update connector: " + e.getMessage(), e);
                }
            }
        }
    }
}