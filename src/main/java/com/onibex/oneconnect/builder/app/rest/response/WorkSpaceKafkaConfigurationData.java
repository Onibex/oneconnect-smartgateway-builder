/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

import com.onibex.oneconnect.builder.domain.workspace.model.WorkSpaceKafkaConfiguration;

public class
WorkSpaceKafkaConfigurationData {

    private String workspaceId;

    private String kafkaAddress;
    private Integer partition;
    private Integer replicas;
    private Long retention;
    private String connectionKey;
    private String connectionSecret;
    private String schemaRegistryUrl;
    private String schemaRegistryPassword;
    private String deploymentType;
    private String securityProtocol;

    public WorkSpaceKafkaConfigurationData(WorkSpaceKafkaConfiguration workSpaceKafkaConfiguration) {
        this.workspaceId = workSpaceKafkaConfiguration.getWorkspaceId();
        this.kafkaAddress = workSpaceKafkaConfiguration.getKafkaAddress();
        this.partition = workSpaceKafkaConfiguration.getPartitionNumber();
        this.replicas = workSpaceKafkaConfiguration.getReplicas();
        this.retention = workSpaceKafkaConfiguration.getRetention();
        this.connectionKey = workSpaceKafkaConfiguration.getConnectionKey();
        this.connectionSecret = workSpaceKafkaConfiguration.getConnectionSecret();
        this.schemaRegistryUrl = workSpaceKafkaConfiguration.getSchemaRegistryUrl();
        this.schemaRegistryPassword = workSpaceKafkaConfiguration.getSchemaRegistryPassword();
        this.deploymentType = workSpaceKafkaConfiguration.getDeploymentType();
        this.securityProtocol = workSpaceKafkaConfiguration.getSecurityProtocol();
    }


    public String getKafkaAddress() {
        return kafkaAddress;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public void setKafkaAddress(String kafkaAddress) {
        this.kafkaAddress = kafkaAddress;
    }

    public Integer getPartition() {
        return partition;
    }

    public void setPartition(Integer partitionNumber) {
        this.partition = partitionNumber;
    }

    public Integer getReplicas() {
        return replicas;
    }

    public void setReplicas(Integer replicas) {
        this.replicas = replicas;
    }

    public Long getRetention() {
        return retention;
    }

    public void setRetention(Long retention) {
        this.retention = retention;
    }

    public String getConnectionKey() {
        return connectionKey;
    }

    public void setConnectionKey(String connectionKey) {
        this.connectionKey = connectionKey;
    }

    public String getConnectionSecret() {
        return connectionSecret;
    }

    public void setConnectionSecret(String connectionSecret) {
        this.connectionSecret = connectionSecret;
    }

    public String getSchemaRegistryUrl() {
        return schemaRegistryUrl;
    }

    public void setSchemaRegistryUrl(String schemaRegistryUrl) {
        this.schemaRegistryUrl = schemaRegistryUrl;
    }

    public String getSchemaRegistryPassword() {
        return schemaRegistryPassword;
    }

    public void setSchemaRegistryPassword(String schemaRegistryPassword) {
        this.schemaRegistryPassword = schemaRegistryPassword;
    }

    public String getDeploymentType() {
        return deploymentType;
    }

    public void setDeploymentType(String deploymentType) {
        this.deploymentType = deploymentType;
    }

    public String getSecurityProtocol() {
        return securityProtocol;
    }

    public void setSecurityProtocol(String securityProtocol) {
        this.securityProtocol = securityProtocol;
    }


}
