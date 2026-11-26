/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.model;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "kafka_connector")
public class KafkaConnector {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private String id;

    @Column(nullable = false, unique = true)
    private String connectorName;

    @Column(nullable = false)
    private String workspaceId;

    @Column(nullable = false)
    private String kafkaSecretId;

    @Column(nullable = false)
    private String companyEmail;

    @Column(nullable = false)
    private String connectorClass;

    @Column(nullable = false)
    private String tasksMax;

    @Column(length = 1000)
    private String topicsRegex;

    @Column(length = 1000)
    private String topics;

    // Human-readable variant the user picked in the wizard (e.g. "SQL Server", "PostgreSQL",
    // "Presto") - needed because those three share the same connectorClass and can't otherwise
    // be told apart without fetching the full live config from Kafka Connect.
    private String connectorVariant;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private String status;

    public KafkaConnector() {
        this.createdAt = LocalDateTime.now();
        this.status = "CREATED";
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

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}