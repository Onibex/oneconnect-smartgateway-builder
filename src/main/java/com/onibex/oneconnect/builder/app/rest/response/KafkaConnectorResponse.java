/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;


import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnector;

import java.time.LocalDateTime;
import java.util.Map;

public class KafkaConnectorResponse {

    private String id;
    private String connectorName;
    private String workspaceId;
    private String connectorClass;
    private String kafkaSecretId;
    private String kafkaSecretName;
    private String companyEmail;
    private String tasksMax;
    private String topicsRegex;
    private String topics;
    private String connectorVariant;
    private Map<String, Object> config;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String status;

    public KafkaConnectorResponse() {
    }

    public KafkaConnectorResponse(KafkaConnector connector, String kafkaSecretName) {
        this.id = connector.getId();
        this.connectorName = connector.getConnectorName();
        this.workspaceId = connector.getWorkspaceId();
        this.connectorClass = connector.getConnectorClass();
        this.kafkaSecretId = connector.getKafkaSecretId();
        this.kafkaSecretName = kafkaSecretName;
        this.companyEmail = connector.getCompanyEmail();
        this.tasksMax = connector.getTasksMax();
        this.topicsRegex = connector.getTopicsRegex();
        this.topics = connector.getTopics();
        this.connectorVariant = connector.getConnectorVariant();
        this.createdAt = connector.getCreatedAt();
        this.updatedAt = connector.getUpdatedAt();
        this.status = connector.getStatus();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConnectorName() {
        return connectorName;
    }

    public void setConnectorName(String connectorName) {
        this.connectorName = connectorName;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getConnectorClass() {
        return connectorClass;
    }

    public void setConnectorClass(String connectorClass) {
        this.connectorClass = connectorClass;
    }

    public String getKafkaSecretId() {
        return kafkaSecretId;
    }

    public void setKafkaSecretId(String kafkaSecretId) {
        this.kafkaSecretId = kafkaSecretId;
    }

    public String getKafkaSecretName() {
        return kafkaSecretName;
    }

    public void setKafkaSecretName(String kafkaSecretName) {
        this.kafkaSecretName = kafkaSecretName;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getTasksMax() {
        return tasksMax;
    }

    public void setTasksMax(String tasksMax) {
        this.tasksMax = tasksMax;
    }

    public String getTopicsRegex() {
        return topicsRegex;
    }

    public void setTopicsRegex(String topicsRegex) {
        this.topicsRegex = topicsRegex;
    }

    public String getTopics() {
        return topics;
    }

    public void setTopics(String topics) {
        this.topics = topics;
    }

    public String getConnectorVariant() {
        return connectorVariant;
    }

    public void setConnectorVariant(String connectorVariant) {
        this.connectorVariant = connectorVariant;
    }

    public Map<String, Object> getConfig() {
        return config;
    }

    public void setConfig(Map<String, Object> config) {
        this.config = config;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}