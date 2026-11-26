/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;

public class WorkSpacesData {

    private String id;

    private String topicPrefix;
    private String companyEmail;
    private String sapEnvironment;
    private String oneConnectPassword;
    private String oneConnectUser;
    private String requestsMemory;
    private String requestsCpu;
    private String limitsMemory;
    private String limitsCpu;

    private String kafkaSecretId;
    private String kafkaSecretName;

    private WorkSpaceKafkaConfigurationData kafkaConfiguration;

    public WorkSpacesData(Workspace workspace,
                          WorkSpaceKafkaConfigurationData workSpaceKafkaConfigurationData,
                          String kafkaSecretName) {
        this.id = workspace.getWorkspaceId();
        this.topicPrefix = workspace.getTopicPrefix();
        this.companyEmail = workspace.getCompanyEmail();
        this.sapEnvironment = workspace.getEnvironment();
        this.oneConnectPassword = workspace.getOneConnectPassword();
        this.oneConnectUser = workspace.getOneConnectUser();
        this.requestsMemory = workspace.getRequestsMemory();
        this.requestsCpu = workspace.getRequestsCpu();
        this.limitsMemory = workspace.getLimitsMemory();
        this.limitsCpu = workspace.getLimitsCpu();
        this.kafkaSecretId = workspace.getKafkaSecretId();
        this.kafkaSecretName = kafkaSecretName;
        this.kafkaConfiguration = workSpaceKafkaConfigurationData;
    }

    public String getTopicPrefix() {
        return topicPrefix;
    }

    public void setTopicPrefix(String topicPrefix) {
        this.topicPrefix = topicPrefix;
    }

    public WorkSpaceKafkaConfigurationData getKafkaConfiguration() {
        return kafkaConfiguration;
    }

    public void setKafkaConfiguration(WorkSpaceKafkaConfigurationData kafkaConfiguration) {
        this.kafkaConfiguration = kafkaConfiguration;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getSapEnvironment() {
        return sapEnvironment;
    }

    public void setSapEnvironment(String sapEnvironment) {
        this.sapEnvironment = sapEnvironment;
    }

    public String getOneConnectPassword() {
        return oneConnectPassword;
    }

    public void setOneConnectPassword(String oneConnectPassword) {
        this.oneConnectPassword = oneConnectPassword;
    }

    public String getOneConnectUser() {
        return oneConnectUser;
    }

    public void setOneConnectUser(String oneConnectUser) {
        this.oneConnectUser = oneConnectUser;
    }

    public String getRequestsMemory() {
        return requestsMemory;
    }

    public void setRequestsMemory(String requestsMemory) {
        this.requestsMemory = requestsMemory;
    }

    public String getRequestsCpu() {
        return requestsCpu;
    }

    public void setRequestsCpu(String requestsCpu) {
        this.requestsCpu = requestsCpu;
    }

    public String getLimitsMemory() {
        return limitsMemory;
    }

    public void setLimitsMemory(String limitsMemory) {
        this.limitsMemory = limitsMemory;
    }

    public String getLimitsCpu() {
        return limitsCpu;
    }

    public void setLimitsCpu(String limitsCpu) {
        this.limitsCpu = limitsCpu;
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
}