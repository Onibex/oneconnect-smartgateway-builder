/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;

public abstract class AbstractKubeService {

    private static final long LOADBALANCER_POLL_INTERVAL_MS = 3000;
    private static final long LOADBALANCER_MAX_WAIT_MS = 60000;

    protected final KubernetesProvider kubernetesProvider;
    protected final KubernetesInfrastructureConfig kubeConfig;

    protected AbstractKubeService(KubernetesProvider kubernetesProvider,
                                  KubernetesInfrastructureConfig kubeConfig) {
        this.kubernetesProvider = kubernetesProvider;
        this.kubeConfig = kubeConfig;
    }

    protected String getFullUrl(String apiPath) {
        return kubeConfig.getDomain() + apiPath;
    }

    /**
     * Polls the given LoadBalancer Service until the cloud provider assigns it an
     * external IP/hostname, or {@code LOADBALANCER_MAX_WAIT_MS} elapses.
     */
    protected String awaitLoadBalancerAddress(String serviceName) {
        String url = getFullUrl(kubeConfig.getCreateServiceApi()) + "/" + serviceName;
        long deadline = System.currentTimeMillis() + LOADBALANCER_MAX_WAIT_MS;

        String address = readLoadBalancerAddress(url);
        while (address == null && System.currentTimeMillis() < deadline) {
            sleep(LOADBALANCER_POLL_INTERVAL_MS);
            address = readLoadBalancerAddress(url);
        }
        return address;
    }

    private String readLoadBalancerAddress(String url) {
        String response = kubernetesProvider.readOperationApi(url);
        if (response == null) {
            return null;
        }

        Gson gson = new Gson();
        JsonObject service = gson.fromJson(response, JsonObject.class);
        JsonObject status = service.getAsJsonObject("status");
        JsonObject loadBalancer = status != null ? status.getAsJsonObject("loadBalancer") : null;
        JsonArray ingress = loadBalancer != null ? loadBalancer.getAsJsonArray("ingress") : null;
        if (ingress == null || ingress.isEmpty()) {
            return null;
        }

        JsonObject firstIngress = ingress.get(0).getAsJsonObject();
        if (firstIngress.has("hostname")) {
            return firstIngress.get("hostname").getAsString();
        }
        if (firstIngress.has("ip")) {
            return firstIngress.get("ip").getAsString();
        }
        return null;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}