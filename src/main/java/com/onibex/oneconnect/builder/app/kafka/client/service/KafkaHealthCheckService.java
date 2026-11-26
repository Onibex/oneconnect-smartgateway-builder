/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.client.service;

import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

@Service
public class KafkaHealthCheckService {

    private static final Logger log = LoggerFactory.getLogger(KafkaHealthCheckService.class);

    public int testKafkaConnection(WorkSpaceKafkaConfigurationRequest request) {
        Properties props = new Properties();
        props.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 5000);
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, request.getKafkaAddress());

        log.info("Checking connection to broker: {}", request.getKafkaAddress());

        try {
            if ("CLOUD".equalsIgnoreCase(request.getDeploymentType())) {
                props.put(AdminClientConfig.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
                props.put("sasl.mechanism", "PLAIN");
                props.put("sasl.jaas.config",
                        "org.apache.kafka.common.security.plain.PlainLoginModule required " +
                                "username=\"" + request.getConnectionKey() + "\" " +
                                "password=\"" + request.getConnectionSecret() + "\";");

            } else if ("ONPREMISE".equalsIgnoreCase(request.getDeploymentType())) {
                String protocol = request.getSecurityProtocol();

                if ("SASL_SSL".equalsIgnoreCase(protocol)) {
                    props.put(AdminClientConfig.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
                    props.put("sasl.mechanism", "PLAIN");
                    props.put("sasl.jaas.config",
                            "org.apache.kafka.common.security.plain.PlainLoginModule required " +
                                    "username=\"" + request.getConnectionKey() + "\" " +
                                    "password=\"" + request.getConnectionSecret() + "\";");
                    props.put("ssl.endpoint.identification.algorithm", "https");

                } else if ("PLAINTEXT".equalsIgnoreCase(protocol)) {
                    props.put(AdminClientConfig.SECURITY_PROTOCOL_CONFIG, "SASL_PLAINTEXT");
                    props.put("sasl.mechanism", "PLAIN");
                    props.put("sasl.jaas.config",
                            "org.apache.kafka.common.security.plain.PlainLoginModule required " +
                                    "username=\"" + request.getConnectionKey() + "\" " +
                                    "password=\"" + request.getConnectionSecret() + "\";");

                } else if ("NO_SECURITY".equalsIgnoreCase(protocol)) {
                    props.put(AdminClientConfig.SECURITY_PROTOCOL_CONFIG, "PLAINTEXT");
                }
            }

            try (AdminClient admin = AdminClient.create(props)) {
                admin.describeCluster().clusterId().get(60, TimeUnit.SECONDS);
                log.info("Successfully connected to broker: {}", request.getKafkaAddress());
                return 200;
            }

        } catch (Exception e) {
            log.error("Failed to connect to broker [{}]: {}", request.getKafkaAddress(), e.getMessage(), e);
            return -1;
        }
    }

    public int testSchemaRegistryConnection(WorkSpaceKafkaConfigurationRequest request) {
        log.info("Checking connection to Schema Registry: {}", request.getSchemaRegistryUrl());

        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = request.getSchemaRegistryUrl();
            HttpHeaders headers = new HttpHeaders();

            String auth = request.getSchemaRegistryPassword();
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);

            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            log.info("Successfully connected to Schema Registry: {} - Status: {}", url, response.getStatusCode().value());
            return response.getStatusCode().value();

        } catch (HttpStatusCodeException e) {
            log.warn("Schema Registry returned error [{}]: {}", request.getSchemaRegistryUrl(), e.getStatusCode().value());
            return e.getStatusCode().value();

        } catch (Exception e) {
            log.error("Failed to connect to Schema Registry [{}]: {}", request.getSchemaRegistryUrl(), e.getMessage(), e);
            return -1;
        }
    }
}