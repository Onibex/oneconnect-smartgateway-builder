/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.templates;

import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@NoArgsConstructor
@Setter
public class KafkaSecretTemplate implements KubernetesManifest {

    private String apiVersion = "v1";
    private String kind = "Secret";
    private SecretMetadata metadata;
    private String type = "Opaque";
    private Map<String, String> stringData;

    public KafkaSecretTemplate(String namespace,
                               String k8sSecretName,
                               String companyEmail,
                               WorkSpaceKafkaConfigurationRequest kafkaConfig) {
        this.metadata = new SecretMetadata(namespace, k8sSecretName, companyEmail);
        this.stringData = buildSecretData(kafkaConfig);
    }

    public KafkaSecretTemplate(String namespace,
                               String k8sSecretName,
                               String companyEmail,
                               Map<String, String> stringData) {
        this.metadata = new SecretMetadata(namespace, k8sSecretName, companyEmail);
        this.stringData = stringData;
    }

    private Map<String, String> buildSecretData(WorkSpaceKafkaConfigurationRequest kafkaConfig) {
        Map<String, String> data = new LinkedHashMap<>();

        data.put("KAFKAPROPERTIES_BOOTSTRAPADDRESS", kafkaConfig.getKafkaAddress());
        data.put("KAFKAPROPERTIES_SASLUSER", kafkaConfig.getConnectionKey());
        data.put("KAFKAPROPERTIES_SASLPASSWORD", kafkaConfig.getConnectionSecret());
        data.put("KAFKAPROPERTIES_SECURITYPROTOCOL", kafkaConfig.getSecurityProtocol());

        if (kafkaConfig.getSchemaRegistryUrl() != null &&
                !kafkaConfig.getSchemaRegistryUrl().trim().isEmpty() &&
                !kafkaConfig.getSchemaRegistryUrl().equalsIgnoreCase("null")) {

            data.put("KAFKAPROPERTIES_SCHEMAREGISTRYURL", kafkaConfig.getSchemaRegistryUrl());

            if (kafkaConfig.getSchemaRegistryPassword() != null &&
                    !kafkaConfig.getSchemaRegistryPassword().trim().isEmpty() &&
                    !kafkaConfig.getSchemaRegistryPassword().equalsIgnoreCase("null")) {

                data.put("KAFKAPROPERTIES_SCHEMAPASSWORD", kafkaConfig.getSchemaRegistryPassword());
            }
        }

        return data;
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class SecretMetadata {
        private String name;
        private String namespace;
        private Map<String, String> labels;

        public SecretMetadata(String namespace, String k8sSecretName, String companyEmail) {
            this.name = k8sSecretName;
            this.namespace = namespace;
            this.labels = new LinkedHashMap<>();
            this.labels.put("oneconnect-company-email", sanitizeForK8s(companyEmail));
            this.labels.put("managed-by", "oneconnect-builder");
        }

        private static String sanitizeForK8s(String value) {
            if (value == null) return "unknown";
            return value.toLowerCase()
                    .replaceAll("[^a-z0-9-.]", "-")
                    .replaceAll("-+", "-")
                    .replaceAll("^-|-$", "");
        }
    }
}