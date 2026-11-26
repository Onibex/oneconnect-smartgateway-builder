/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.request;


import lombok.Getter;
import lombok.Setter;

public class WorkspaceRequest {

    private String topicPrefix;
    private String companyEmail;
    private String sapEnvironment;
    private String oneConnectPassword;
    private String oneConnectUser;
    private Resources resources;

    private String kafkaSecretId;
    private String kafkaSecretName;

    private WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest;

    public WorkspaceRequest() {
    }

    public String getTopicPrefix() {
        return topicPrefix;
    }

    public void setTopicPrefix(String topicPrefix) {
        this.topicPrefix = topicPrefix;
    }

    public WorkSpaceKafkaConfigurationRequest getWorkSpaceKafkaConfigurationRequest() {
        return workSpaceKafkaConfigurationRequest;
    }

    public void setWorkSpaceKafkaConfigurationRequest(WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest) {
        this.workSpaceKafkaConfigurationRequest = workSpaceKafkaConfigurationRequest;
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

    public Resources getResources() {
        return resources;
    }

    public void setResources(Resources resources) {
        this.resources = resources;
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

    @Getter
    @Setter
    public static class Resources {
        private String requestsMemory;
        private String requestsCpu;
        private String limitsMemory;
        private String limitsCpu;

        public Resources() {
        }

    }
}
