/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnectDeployment;
import java.time.LocalDateTime;

public class KafkaConnectDeploymentResponse {

    private String id;
    private String workspaceId;
    private String kafkaSecretId;
    private String deploymentName;
    private String serviceUrl;
    private String status;
    private LocalDateTime createdAt;

    public KafkaConnectDeploymentResponse() {}

    public KafkaConnectDeploymentResponse(KafkaConnectDeployment deployment) {
        this.id = deployment.getId();
        this.workspaceId = deployment.getWorkspaceId();
        this.kafkaSecretId = deployment.getKafkaSecretId();
        this.deploymentName = deployment.getDeploymentName();
        this.serviceUrl = deployment.getServiceUrl();
        this.status = deployment.getStatus();
        this.createdAt = deployment.getCreatedAt();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getDeploymentName() {
        return deploymentName;
    }

    public void setDeploymentName(String deploymentName) {
        this.deploymentName = deploymentName;
    }

    public String getServiceUrl() {
        return serviceUrl;
    }

    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
