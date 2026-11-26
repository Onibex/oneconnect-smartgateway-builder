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
public class AskSapServiceTemplate implements KubernetesManifest {

    private String apiVersion = "v1";
    private String kind = "Service";
    private Metadata metadata;
    private Spec spec;

    public AskSapServiceTemplate(String askSapId) {
        Metadata metadata = new Metadata(new Labels(askSapId), askSapId);
        this.metadata = metadata;
        this.spec = new Spec(askSapId);
        this.spec.getPorts().add(new Port());
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Metadata {
        public Labels labels;
        public String name;

        public Metadata(Labels labels, String askSapId) {
            this.labels = labels;
            this.name = "asksap-" + askSapId;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Labels {
        public String oneconnect;
        public String app;

        public Labels(String askSapId) {
            this.oneconnect = askSapId + "-asksap";
            this.app = "asksap";
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Spec {
        public String type = "ClusterIP";
        public Selector selector;
        public List<Port> ports;

        public Spec(String askSapId) {
            this.selector = new Selector(askSapId);
            this.ports = new ArrayList<>();
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Selector {
        public String oneconnect;

        public Selector(String askSapId) {
            this.oneconnect = askSapId + "-asksap";
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Port {
        public String protocol = "TCP";
        public Integer port = 8080;
        public Integer target = 8080;
    }
}
