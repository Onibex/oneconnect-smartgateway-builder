/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.service;

import com.onibex.oneconnect.builder.app.kubernetes.provider.AbstractKubeService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesSapOtelBridgeProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.SapOtelBridgeDeploymentTemplate;
import com.onibex.oneconnect.builder.app.kubernetes.provider.templates.SapOtelBridgeLoadBalancerTemplate;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.model.SapOtelBridge;
import org.springframework.stereotype.Service;

@Service
public class KubeSapOtelBridgeService extends AbstractKubeService {

    private final KubernetesSapOtelBridgeProperties bridgeProperties;

    public KubeSapOtelBridgeService(KubernetesProvider kubernetesProvider,
                                    KubernetesInfrastructureConfig kubeConfig,
                                    KubernetesSapOtelBridgeProperties bridgeProperties) {
        super(kubernetesProvider, kubeConfig);
        this.bridgeProperties = bridgeProperties;
    }

    public void createDeploymentSapOtelBridge(SapOtelBridge bridge, String sapUser, String sapPassword) {
        SapOtelBridgeDeploymentTemplate template = new SapOtelBridgeDeploymentTemplate(bridge, bridgeProperties, sapUser, sapPassword);
        // Uso de parámetros compartidos a través de kubeConfig
        kubernetesProvider.processManifiest(template, getFullUrl(kubeConfig.getCreatedeploymentapi()));
    }

    public void createLoadBalancer(SapOtelBridge bridge) {
        SapOtelBridgeLoadBalancerTemplate template = new SapOtelBridgeLoadBalancerTemplate(bridge, bridgeProperties);
        kubernetesProvider.processManifiest(template, getFullUrl(kubeConfig.getCreateServiceApi()));
    }

    public String getLoadBalancerAddress(String bridgeId) {
        return awaitLoadBalancerAddress("sap-otel-bridge-" + bridgeId + "-lb");
    }

    public void deleteSapOtelBridgeResources(String bridgeId) {
        String deploymentName = "sap-otel-bridge-" + bridgeId;
        String loadBalancerName = "sap-otel-bridge-" + bridgeId + "-lb";

        kubernetesProvider.deleteResource(deploymentName, getFullUrl(kubeConfig.getDeletedeploymentapi()));
        kubernetesProvider.deleteResource(loadBalancerName, getFullUrl(kubeConfig.getDeleteserviceapi()));
    }
}

