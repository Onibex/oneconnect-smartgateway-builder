/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.model;

import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import jakarta.persistence.*;

@Entity
public class WorkSpaceKafkaConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(unique = true, nullable = false)
    private String workspaceId;
    private String kafkaAddress;
    private Integer partitionNumber;
    private Integer replicas;
    private Long retention;
    private String connectionKey;
    private String connectionSecret;
    private String schemaRegistryUrl;
    private String schemaRegistryPassword;
    private String deploymentType;
    private String securityProtocol;


    public WorkSpaceKafkaConfiguration() {
    }

    public WorkSpaceKafkaConfiguration(String workspaceId, WorkSpaceKafkaConfigurationRequest workSpaceConfigurationRequest) {
        this.workspaceId = workspaceId;
        this.connectionKey = workSpaceConfigurationRequest.getConnectionKey();
        this.connectionSecret = workSpaceConfigurationRequest.getConnectionSecret();
        this.partitionNumber = workSpaceConfigurationRequest.getPartition();
        this.replicas = workSpaceConfigurationRequest.getReplicas();
        this.retention = workSpaceConfigurationRequest.getRetention();
        this.kafkaAddress = workSpaceConfigurationRequest.getKafkaAddress();
        this.schemaRegistryUrl = workSpaceConfigurationRequest.getSchemaRegistryUrl();
        this.schemaRegistryPassword = workSpaceConfigurationRequest.getSchemaRegistryPassword();
        this.deploymentType = workSpaceConfigurationRequest.getDeploymentType();
        this.securityProtocol = workSpaceConfigurationRequest.getSecurityProtocol();
    }

    public String getId() {
        return id;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getPartitionNumber() {
        return partitionNumber;
    }

    public void setPartitionNumber(Integer partitionNumber) {
        this.partitionNumber = partitionNumber;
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

    public String getKafkaAddress() {
        return kafkaAddress;
    }

    public void setKafkaAddress(String kafkaAddress) {
        this.kafkaAddress = kafkaAddress;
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
