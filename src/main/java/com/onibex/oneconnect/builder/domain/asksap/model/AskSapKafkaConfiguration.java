/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.model;

import com.onibex.oneconnect.builder.app.rest.request.AskSapKafkaConfigurationRequest;

import jakarta.persistence.*;

@Entity
@Table(name = "ask_sap_kafka_configuration")
public class AskSapKafkaConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String askSapId;

    private Integer partitionNumber;
    private Integer replicas;
    private Long retention;
    private String deploymentType;

    public AskSapKafkaConfiguration() {
    }

    public AskSapKafkaConfiguration(String askSapId, AskSapKafkaConfigurationRequest request, String deploymentType) {
        this.askSapId = askSapId;
        this.partitionNumber = request.getPartition();
        this.replicas = request.getReplicas();
        this.retention = request.getRetention();
        this.deploymentType = deploymentType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAskSapId() {
        return askSapId;
    }

    public void setAskSapId(String askSapId) {
        this.askSapId = askSapId;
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

    public String getDeploymentType() {
        return deploymentType;
    }

    public void setDeploymentType(String deploymentType) {
        this.deploymentType = deploymentType;
    }
}
