/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.model;

import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;


@Entity
@Table(name = "workspace", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"topicPrefix", "companyEmail", "environment"})})
public class Workspace {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private String workspaceId;

    @Column(nullable = false)
    private String topicPrefix;
    private String oneConnectPassword;
    private String oneConnectUser;
    private String environment;
    private String companyEmail;

    @Column(nullable = false)
    private String kafkaSecretId;

    private String requestsMemory;
    private String requestsCpu;
    private String limitsMemory;
    private String limitsCpu;

    private String loadBalancerAddress;

    public Workspace() {
    }
    public Workspace(WorkspaceRequest workspaceRequest) {
        this.topicPrefix = workspaceRequest.getTopicPrefix();
        this.oneConnectUser = workspaceRequest.getOneConnectUser();
        this.companyEmail = workspaceRequest.getCompanyEmail();
        this.environment = workspaceRequest.getSapEnvironment();
        String password = workspaceRequest.getOneConnectPassword();
        this.oneConnectPassword = "*".repeat(password.length() - 4) + password.substring(password.length() - 4);
        WorkspaceRequest.Resources resources = workspaceRequest.getResources();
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

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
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

    public String getLoadBalancerAddress() {
        return loadBalancerAddress;
    }

    public void setLoadBalancerAddress(String loadBalancerAddress) {
        this.loadBalancerAddress = loadBalancerAddress;
    }
}
