/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

public class AskSapRequest {

    private String topicPrefix;
    private String companyEmail;
    private String sapEnvironment;
    private String oneConnectPassword;
    private String oneConnectUser;
    private Resources resources;

    @NotBlank(message = "kafkaSecretId is required for AskSap")
    private String kafkaSecretId;

    @NotBlank(message = "workspaceId is required for AskSap")
    private String workspaceId;

    private AskSapKafkaConfigurationRequest askSapKafkaConfigurationRequest;

    public AskSapRequest() {
    }

    public String getTopicPrefix() {
        return topicPrefix;
    }

    public void setTopicPrefix(String topicPrefix) {
        this.topicPrefix = topicPrefix;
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

    public Resources getResources() {
        return resources;
    }

    public void setResources(Resources resources) {
        this.resources = resources;
    }

    public String getKafkaSecretId() {
        return kafkaSecretId;
    }

    public void setKafkaSecretId(String kafkaSecretId) {
        this.kafkaSecretId = kafkaSecretId;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public AskSapKafkaConfigurationRequest getAskSapKafkaConfigurationRequest() {
        return askSapKafkaConfigurationRequest;
    }

    public void setAskSapKafkaConfigurationRequest(AskSapKafkaConfigurationRequest askSapKafkaConfigurationRequest) {
        this.askSapKafkaConfigurationRequest = askSapKafkaConfigurationRequest;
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
