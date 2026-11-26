/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.request;

public class KafkaConnectDeploymentRequest {
    
    private String workspaceId;
    private String kafkaSecretId;
    private Integer replicas = 1;
    private String keyConverter = "org.apache.kafka.connect.json.JsonConverter";
    private String valueConverter = "org.apache.kafka.connect.json.JsonConverter";
    private Integer storageReplicationFactor = 1;

    public KafkaConnectDeploymentRequest() {}

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getKafkaSecretId() {
        return kafkaSecretId;
    }

    public void setKafkaSecretId(String kafkaSecretId) {
        this.kafkaSecretId = kafkaSecretId;
    }

    public Integer getReplicas() {
        return replicas;
    }

    public void setReplicas(Integer replicas) {
        this.replicas = replicas;
    }

    public String getKeyConverter() {
        return keyConverter;
    }

    public void setKeyConverter(String keyConverter) {
        this.keyConverter = keyConverter;
    }

    public String getValueConverter() {
        return valueConverter;
    }

    public void setValueConverter(String valueConverter) {
        this.valueConverter = valueConverter;
    }

    public Integer getStorageReplicationFactor() {
        return storageReplicationFactor;
    }

    public void setStorageReplicationFactor(Integer storageReplicationFactor) {
        this.storageReplicationFactor = storageReplicationFactor;
    }
}
