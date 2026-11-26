/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.templates;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Setter
public class KafkaConnectServiceTemplate implements KubernetesManifest {

    private String apiVersion = "v1";
    private String kind = "Service";
    private Metadata metadata;
    private Spec spec;

    public KafkaConnectServiceTemplate(String workspaceId, String namespace) {
        String serviceName = "connect-" + workspaceId;

        this.metadata = new Metadata(serviceName, namespace, workspaceId);
        this.spec = new Spec(workspaceId);
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Metadata {
        public String name;
        public String namespace;
        public Selector labels;

        public Metadata(String name, String namespace, String workspaceId) {
            this.name = name;
            this.namespace = namespace;
            this.labels = new Selector(workspaceId);
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Selector {
        public String app;
        public String workspace;

        public Selector(String workspaceId) {
            this.app = "connect-cluster";
            this.workspace = workspaceId;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    class Spec {
        public Selector selector;
        public List<Port> ports;

        public Spec(String workspaceId) {
            this.selector = new Selector(workspaceId);
            this.ports = new ArrayList<>();
            this.ports.add(new Port(8083, 8083));
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Port {
        public String name;
        public int port;
        public int targetPort;

        public Port(int port, int targetPort) {
            this.name = "http";
            this.port = port;
            this.targetPort = targetPort;
        }
    }
}
