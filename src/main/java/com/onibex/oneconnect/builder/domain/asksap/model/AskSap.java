/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.model;

import com.onibex.oneconnect.builder.app.rest.request.AskSapRequest;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "ask_sap", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"topicPrefix", "companyEmail", "environment"})})
public class AskSap {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private String askSapId;

    @Column(nullable = false)
    private String topicPrefix;
    private String oneConnectPassword;
    private String oneConnectUser;
    private String environment;
    private String companyEmail;

    @Column(nullable = false)
    private String kafkaSecretId;

    @Column(nullable = false)
    private String workspaceId;

    private String requestsMemory;
    private String requestsCpu;
    private String limitsMemory;
    private String limitsCpu;

    private String loadBalancerAddress;

    public AskSap() {
    }

    public AskSap(AskSapRequest request) {
        this.topicPrefix = request.getTopicPrefix();
        this.oneConnectUser = request.getOneConnectUser();
        this.companyEmail = request.getCompanyEmail();
        this.environment = request.getSapEnvironment();
        String password = request.getOneConnectPassword();
        this.oneConnectPassword = "*".repeat(password.length() - 4) + password.substring(password.length() - 4);
        AskSapRequest.Resources resources = request.getResources();
        if (resources != null) {
            this.requestsMemory = resources.getRequestsMemory();
            this.requestsCpu = resources.getRequestsCpu();
            this.limitsMemory = resources.getLimitsMemory();
            this.limitsCpu = resources.getLimitsCpu();
        } else {
            this.requestsMemory = "";
            this.requestsCpu = "";
            this.limitsMemory = "";
            this.limitsCpu = "";
        }
    }

    public String getAskSapId() {
        return askSapId;
    }

    public void setAskSapId(String askSapId) {
        this.askSapId = askSapId;
    }

    public String getTopicPrefix() {
        return topicPrefix;
    }

    public void setTopicPrefix(String topicPrefix) {
        this.topicPrefix = topicPrefix;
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

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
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

    public String getLoadBalancerAddress() {
        return loadBalancerAddress;
    }

    public void setLoadBalancerAddress(String loadBalancerAddress) {
        this.loadBalancerAddress = loadBalancerAddress;
    }
}
