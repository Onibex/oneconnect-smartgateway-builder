/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.templates;

import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesSapOtelBridgeProperties;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.model.SapOtelBridge;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Setter
public class SapOtelBridgeLoadBalancerTemplate implements KubernetesManifest {

    private String apiVersion = "v1";
    private String kind = "Service";
    private Metadata metadata;
    private Spec spec;

    public SapOtelBridgeLoadBalancerTemplate(SapOtelBridge sapOtelBridge, KubernetesSapOtelBridgeProperties bridgeProperties) {
        String bridgeId = sapOtelBridge.getId();
        this.metadata = new Metadata(bridgeProperties.getNamespace(), bridgeId);
        this.spec = new Spec(bridgeId);
        this.spec.getPorts().add(new Port());
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Metadata {
        private String name;
        private String namespace;
        private Labels labels;

        public Metadata(String namespace, String bridgeId) {
            this.name = "sap-otel-bridge-" + bridgeId + "-lb";
            this.namespace = namespace;
            this.labels = new Labels(bridgeId);
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Labels {
        private String app;

        public Labels(String bridgeId) {
            this.app = "sap-otel-bridge-" + bridgeId;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Spec {
        private String type = "LoadBalancer";
        private Labels selector;
        private List<Port> ports;

        public Spec(String bridgeId) {
            this.selector = new Labels(bridgeId);
            this.ports = new ArrayList<>();
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Port {
        private String protocol = "TCP";
        private Integer port = 9124;
        private Integer target = 9124;
    }
}
