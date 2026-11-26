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
public class SapOtelBridgeDeploymentTemplate implements KubernetesManifest {

    private String apiVersion = "apps/v1";
    private String kind = "Deployment";
    private Metadata metadata;
    private Spec spec;

    public SapOtelBridgeDeploymentTemplate(
            SapOtelBridge sapOtelBridge,
            KubernetesSapOtelBridgeProperties kubernetesWorkSpaceProperties,
            String sapUser,
            String sapPassword
    ) {
        String bridgeId = sapOtelBridge.getId();
        String workspaceId = sapOtelBridge.getWorkspaceId();
        this.metadata = new Metadata(
                kubernetesWorkSpaceProperties.getNamespace(),
                bridgeId
        );
        this.spec = new Spec(
                bridgeId,
                workspaceId,
                kubernetesWorkSpaceProperties,
                sapUser,
                sapPassword
        );
    }

    // ================= METADATA =================

    @Getter
    @NoArgsConstructor
    @Setter
    static class Metadata {
        private String name;
        private String namespace;
        private Labels labels;

        public Metadata(String namespace, String bridgeId) {
            this.name = "sap-otel-bridge-" + bridgeId;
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

    // ================= SPEC =================

    @Getter
    @NoArgsConstructor
    @Setter
    static class Spec {
        private int replicas = 1;
        private Selector selector;
        private Template template;

        public Spec(
                String bridgeId,
                String workspaceId,
                KubernetesSapOtelBridgeProperties kubernetesWorkSpaceProperties,
                String sapUser,
                String sapPassword
        ) {
            this.selector = new Selector(bridgeId);
            this.template = new Template(
                    bridgeId,
                    workspaceId,
                    kubernetesWorkSpaceProperties,
                    sapUser,
                    sapPassword
            );
        }
    }

    @Getter
    @Setter
    static class Selector {
        private Labels matchLabels;

        public Selector(String bridgeId) {
            this.matchLabels = new Labels(bridgeId);
        }
    }

    // ================= POD TEMPLATE =================

    @Getter
    @NoArgsConstructor
    @Setter
    static class Template {
        private Metadata metadata;
        private PodSpec spec;

        public Template(
                String bridgeId,
                String workspaceId,
                KubernetesSapOtelBridgeProperties kubernetesWorkSpaceProperties,
                String sapUser,
                String sapPassword
        ) {
            this.metadata = new Metadata(null, bridgeId);
            this.spec = new PodSpec(
                    bridgeId,
                    workspaceId,
                    kubernetesWorkSpaceProperties,
                    sapUser,
                    sapPassword
            );
        }
    }

    // ================= POD SPEC =================

    @Getter
    @NoArgsConstructor
    @Setter
    static class PodSpec {
        private List<ImagePullSecrets> imagePullSecrets;
        private List<Container> containers;

        public PodSpec(
                String bridgeId,
                String workspaceId,
                KubernetesSapOtelBridgeProperties kubernetesWorkSpaceProperties,
                String sapUser,
                String sapPassword
        ) {
            this.imagePullSecrets = new ArrayList<>();
            this.imagePullSecrets.add(new ImagePullSecrets("docker-hub-credentials"));

            this.containers = new ArrayList<>();
            this.containers.add(
                    new Container(
                            bridgeId,
                            workspaceId,
                            kubernetesWorkSpaceProperties,
                            sapUser,
                            sapPassword
                    )
            );
        }
    }

    // ================= CONTAINER =================

    @Getter
    @NoArgsConstructor
    @Setter
    static class Container {
        private String name;
        private String image;
        private List<Port> ports;
        private List<EnvVar> env;
        private Resources resources;

        public Container(
                String bridgeId,
                String workspaceId,
                KubernetesSapOtelBridgeProperties kubernetesWorkSpaceProperties,
                String sapUser,
                String sapPassword
        ) {
            this.image = "onibexenjoy/sap-otel-bridge:" + kubernetesWorkSpaceProperties.getVersion();
            this.name = "sap-otel-bridge-" +
                    kubernetesWorkSpaceProperties.getNamespace() +
                    "-" + bridgeId;

            this.ports = new ArrayList<>();
            this.ports.add(new Port("http", 9124));

            this.env = new ArrayList<>();
            this.env.add(new EnvVar("OTEL_EXPORTER_OTLP_ENDPOINT", kubernetesWorkSpaceProperties.getOtelurl()));
            this.env.add(new EnvVar("SAPPROPERTIES_USER", sapUser));
            this.env.add(new EnvVar("SAPPROPERTIES_PASSWORD", sapPassword));
            this.env.add(new EnvVar("SAPPROPERTIES_ID", bridgeId));

            // Telemetry toggles + oneconnect-logs reporting (logs_sap flow)
            this.env.add(new EnvVar("TELEMETRY_OTEL_ENABLED", kubernetesWorkSpaceProperties.getOtelenabled()));
            this.env.add(new EnvVar("TELEMETRY_LOGS_ENABLED", kubernetesWorkSpaceProperties.getLogsenabled()));
            this.env.add(new EnvVar("TELEMETRY_LOGS_ENDPOINT", kubernetesWorkSpaceProperties.getLogsurl()));
            this.env.add(new EnvVar("TELEMETRY_LOGS_WORKSPACEID", workspaceId));

            this.resources = new Resources("256Mi", "200m", "512Mi", "500m");
        }
    }

    // ================= SUPPORT =================

    @Getter
    @NoArgsConstructor
    @Setter
    static class ImagePullSecrets {
        private String name;

        public ImagePullSecrets(String name) {
            this.name = name;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Port {
        private String name;
        private int containerPort;

        public Port(String name, int containerPort) {
            this.name = name;
            this.containerPort = containerPort;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class EnvVar {
        private String name;
        private String value;

        public EnvVar(String name, String value) {
            this.name = name;
            this.value = value;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Resources {
        private ResourceRequests requests;
        private ResourceLimits limits;

        public Resources(String requestMemory, String requestCpu, String limitMemory, String limitCpu) {
            this.requests = new ResourceRequests(requestMemory, requestCpu);
            this.limits = new ResourceLimits(limitMemory, limitCpu);
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class ResourceRequests {
        private String memory;
        private String cpu;

        public ResourceRequests(String memory, String cpu) {
            this.memory = memory;
            this.cpu = cpu;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class ResourceLimits {
        private String memory;
        private String cpu;

        public ResourceLimits(String memory, String cpu) {
            this.memory = memory;
            this.cpu = cpu;
        }
    }
}
