/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

import com.onibex.oneconnect.builder.domain.asksap.model.AskSap;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSapKafkaConfiguration;

public class AskSapData {

    private String askSapId;
    private String workspaceId;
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
    private KafkaConfigData kafkaConfiguration;

    public AskSapData(AskSap askSap, AskSapKafkaConfiguration kafkaConfiguration) {
        this.askSapId = askSap.getAskSapId();
        this.workspaceId = askSap.getWorkspaceId();
        this.topicPrefix = askSap.getTopicPrefix();
        this.companyEmail = askSap.getCompanyEmail();
        this.sapEnvironment = askSap.getEnvironment();
        this.oneConnectPassword = askSap.getOneConnectPassword();
        this.oneConnectUser = askSap.getOneConnectUser();
        this.requestsMemory = askSap.getRequestsMemory();
        this.requestsCpu = askSap.getRequestsCpu();
        this.limitsMemory = askSap.getLimitsMemory();
        this.limitsCpu = askSap.getLimitsCpu();
        this.kafkaSecretId = askSap.getKafkaSecretId();
        if (kafkaConfiguration != null) {
            this.kafkaConfiguration = new KafkaConfigData(kafkaConfiguration);
        }
    }

    public String getAskSapId() { return askSapId; }
    public void setAskSapId(String askSapId) { this.askSapId = askSapId; }

    public String getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(String workspaceId) { this.workspaceId = workspaceId; }

    public String getTopicPrefix() { return topicPrefix; }
    public void setTopicPrefix(String topicPrefix) { this.topicPrefix = topicPrefix; }

    public String getCompanyEmail() { return companyEmail; }
    public void setCompanyEmail(String companyEmail) { this.companyEmail = companyEmail; }

    public String getSapEnvironment() { return sapEnvironment; }
    public void setSapEnvironment(String sapEnvironment) { this.sapEnvironment = sapEnvironment; }

    public String getOneConnectPassword() { return oneConnectPassword; }
    public void setOneConnectPassword(String oneConnectPassword) { this.oneConnectPassword = oneConnectPassword; }

    public String getOneConnectUser() { return oneConnectUser; }
    public void setOneConnectUser(String oneConnectUser) { this.oneConnectUser = oneConnectUser; }

    public String getRequestsMemory() { return requestsMemory; }
    public void setRequestsMemory(String requestsMemory) { this.requestsMemory = requestsMemory; }

    public String getRequestsCpu() { return requestsCpu; }
    public void setRequestsCpu(String requestsCpu) { this.requestsCpu = requestsCpu; }

    public String getLimitsMemory() { return limitsMemory; }
    public void setLimitsMemory(String limitsMemory) { this.limitsMemory = limitsMemory; }

    public String getLimitsCpu() { return limitsCpu; }
    public void setLimitsCpu(String limitsCpu) { this.limitsCpu = limitsCpu; }

    public String getKafkaSecretId() { return kafkaSecretId; }
    public void setKafkaSecretId(String kafkaSecretId) { this.kafkaSecretId = kafkaSecretId; }

    public KafkaConfigData getKafkaConfiguration() { return kafkaConfiguration; }
    public void setKafkaConfiguration(KafkaConfigData kafkaConfiguration) { this.kafkaConfiguration = kafkaConfiguration; }

    public static class KafkaConfigData {
        private Integer partition;
        private Integer replicas;
        private Long retention;
        private String deploymentType;

        public KafkaConfigData(AskSapKafkaConfiguration config) {
            this.partition = config.getPartitionNumber();
            this.replicas = config.getReplicas();
            this.retention = config.getRetention();
            this.deploymentType = config.getDeploymentType();
        }

        public Integer getPartition() { return partition; }
        public void setPartition(Integer partition) { this.partition = partition; }

        public Integer getReplicas() { return replicas; }
        public void setReplicas(Integer replicas) { this.replicas = replicas; }

        public Long getRetention() { return retention; }
        public void setRetention(Long retention) { this.retention = retention; }

        public String getDeploymentType() { return deploymentType; }
        public void setDeploymentType(String deploymentType) { this.deploymentType = deploymentType; }
    }
}
