/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "kubernetes")
@Getter
@Setter
public class KubernetesInfrastructureConfig {
    private String domain;
    private String tokenpath;
    private String createdeploymentapi;
    private String createServiceApi;
    private String deletedeploymentapi;
    private String deleteserviceapi;
    private String ingressApi;
    private String listdeploymentsapi;
    private String createsecretapi;
    private String deletesecretapi;
}
