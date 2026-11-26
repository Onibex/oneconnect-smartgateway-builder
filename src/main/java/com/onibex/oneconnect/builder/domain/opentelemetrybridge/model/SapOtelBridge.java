/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.opentelemetrybridge.model;

import com.onibex.oneconnect.builder.app.rest.request.SapOtelRequest;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.UuidGenerator;

@Entity
public class SapOtelBridge {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private String id;
    private String username;
    private String name;
    private String workspaceId;
    private String loadBalancerAddress;

    public SapOtelBridge(SapOtelRequest sapOtelRequest) {
        this.username = sapOtelRequest.getUsername();
        this.name = sapOtelRequest.getName();
        this.workspaceId = sapOtelRequest.getWorkspaceId();
    }

    public SapOtelBridge() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getLoadBalancerAddress() {
        return loadBalancerAddress;
    }

    public void setLoadBalancerAddress(String loadBalancerAddress) {
        this.loadBalancerAddress = loadBalancerAddress;
    }
}
