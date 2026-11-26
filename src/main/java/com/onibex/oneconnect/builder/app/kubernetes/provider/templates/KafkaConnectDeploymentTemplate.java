/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.templates;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Setter
public class KafkaConnectDeploymentTemplate implements KubernetesManifest {

    private String apiVersion = "apps/v1";
    private String kind = "Deployment";
    private Metadata metadata;
    private Spec spec;

    public KafkaConnectDeploymentTemplate(String workspaceId,
                                          String k8sSecretName,
                                          String namespace,
                                          String dockerImage,
                                          int replicas,
                                          String keyConverter,
                                          String valueConverter,
                                          int storageReplicationFactor,
                                          String securityProtocol,
                                          String jaasConfig) {

        String deploymentName = "connect-" + workspaceId;

        Metadata metadata = new Metadata(deploymentName, namespace, workspaceId);
        this.metadata = metadata;
        this.spec = new Spec(metadata, workspaceId, k8sSecretName, dockerImage, replicas, keyConverter, valueConverter, storageReplicationFactor, securityProtocol, jaasConfig);
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Metadata {
        public Labels labels;
        public String name;
        public String namespace;

        public Metadata(String deploymentName, String namespace, String workspaceId) {
            this.labels = new Labels("connect-cluster", workspaceId);
            this.name = deploymentName;
            this.namespace = namespace;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Labels {
        public String app;
        public String workspace;

        public Labels(String app, String workspaceId) {
            this.app = app;
            this.workspace = workspaceId;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    class Spec {
        public int replicas;
        public Selector selector;
        public Template template;

        public Spec(Metadata metadata, String workspaceId, String k8sSecretName, String dockerImage, int replicas, String keyConverter, String valueConverter, int storageReplicationFactor, String securityProtocol, String jaasConfig) {
            this.replicas = replicas;
            this.selector = new Selector(metadata.labels);
            this.template = new Template(metadata, workspaceId, k8sSecretName, dockerImage, keyConverter, valueConverter, storageReplicationFactor, securityProtocol, jaasConfig);
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Selector {
        public Labels matchLabels;

        public Selector(Labels matchLabels) {
            this.matchLabels = matchLabels;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    public class Template {
        public Metadata metadata;
        public PodSpec spec;

        public Template(Metadata metadata, String workspaceId, String k8sSecretName, String dockerImage, String keyConverter, String valueConverter, int storageReplicationFactor, String securityProtocol, String jaasConfig) {
            this.metadata = metadata;
            this.spec = new PodSpec(metadata.name, workspaceId, k8sSecretName, dockerImage, keyConverter, valueConverter, storageReplicationFactor, securityProtocol, jaasConfig);
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    class PodSpec {
        public List<ImagePullSecrets> imagePullSecrets;
        public List<Container> containers;

        public PodSpec(String deploymentName, String workspaceId, String k8sSecretName, String dockerImage, String keyConverter, String valueConverter, int storageReplicationFactor, String securityProtocol, String jaasConfig) {
            this.imagePullSecrets = new ArrayList<>();
            this.imagePullSecrets.add(new ImagePullSecrets("docker-hub-credentials"));

            this.containers = new ArrayList<>();
            this.containers.add(new Container(deploymentName, workspaceId, k8sSecretName, dockerImage, keyConverter, valueConverter, storageReplicationFactor, securityProtocol, jaasConfig));
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class ImagePullSecrets {
        public String name;

        public ImagePullSecrets(String name) {
            this.name = name;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Container {
        public String image;
        public String name;
        public List<Port> ports;
        public Resources resources;
        public List<EnvVar> env;

        public Container(String deploymentName, String workspaceId, String k8sSecretName, String dockerImage, String keyConverter, String valueConverter, int storageReplicationFactor, String securityProtocol, String jaasConfig) {
            this.name = "connect";
            this.image = dockerImage;

            this.ports = new ArrayList<>();
            this.ports.add(new Port(8083));

            // Hardcoded limits as requested
            this.resources = new Resources("1Gi", "250m", "2560Mi", "500m");

            this.env = buildEnvVars(deploymentName, workspaceId, k8sSecretName, keyConverter, valueConverter, storageReplicationFactor, securityProtocol, jaasConfig);
        }

        private List<EnvVar> buildEnvVars(String deploymentName, String workspaceId, String k8sSecretName, String keyConverter, String valueConverter, int storageReplicationFactor, String securityProtocol, String jaasConfig) {
            List<EnvVar> envVars = new ArrayList<>();

            envVars.add(EnvVar.fromSecret("CONNECT_BOOTSTRAP_SERVERS", k8sSecretName, "KAFKAPROPERTIES_BOOTSTRAPADDRESS"));

            // Use translated native Kafka security protocol passed from service layer
            envVars.add(new EnvVar("CONNECT_SECURITY_PROTOCOL", securityProtocol));

            // Only add SASL config if protocol is SASL-based
            boolean isSasl = securityProtocol != null && securityProtocol.startsWith("SASL_");
            if (isSasl) {
                envVars.add(new EnvVar("CONNECT_SASL_MECHANISM", "PLAIN"));
                envVars.add(new EnvVar("CONNECT_SASL_JAAS_CONFIG", jaasConfig != null ? jaasConfig : ""));
            }

            envVars.add(new EnvVar("CONNECT_REST_ADVERTISED_HOST_NAME", deploymentName));
            envVars.add(new EnvVar("CONNECT_GROUP_ID", "connect-group-" + workspaceId));
            envVars.add(new EnvVar("CONNECT_CONFIG_STORAGE_TOPIC", "connect-configs-" + workspaceId));
            envVars.add(new EnvVar("CONNECT_OFFSET_STORAGE_TOPIC", "connect-offsets-" + workspaceId));
            envVars.add(new EnvVar("CONNECT_STATUS_STORAGE_TOPIC", "connect-status-" + workspaceId));

            envVars.add(new EnvVar("CONNECT_CONFIG_STORAGE_REPLICATION_FACTOR", String.valueOf(storageReplicationFactor)));
            envVars.add(new EnvVar("CONNECT_OFFSET_STORAGE_REPLICATION_FACTOR", String.valueOf(storageReplicationFactor)));
            envVars.add(new EnvVar("CONNECT_STATUS_STORAGE_REPLICATION_FACTOR", String.valueOf(storageReplicationFactor)));

            envVars.add(new EnvVar("CONNECT_KEY_CONVERTER", keyConverter));
            envVars.add(new EnvVar("CONNECT_VALUE_CONVERTER", valueConverter));

            envVars.add(EnvVar.fromSecret("CONNECT_KEY_CONVERTER_SCHEMA_REGISTRY_URL", k8sSecretName, "KAFKAPROPERTIES_SCHEMAREGISTRYURL"));
            envVars.add(EnvVar.fromSecret("CONNECT_VALUE_CONVERTER_SCHEMA_REGISTRY_URL", k8sSecretName, "KAFKAPROPERTIES_SCHEMAREGISTRYURL"));

            // Auth for schema registry
            envVars.add(new EnvVar("CONNECT_KEY_CONVERTER_BASIC_AUTH_CREDENTIALS_SOURCE", "USER_INFO"));
            envVars.add(new EnvVar("CONNECT_VALUE_CONVERTER_BASIC_AUTH_CREDENTIALS_SOURCE", "USER_INFO"));
            envVars.add(EnvVar.fromSecret("CONNECT_VALUE_CONVERTER_SCHEMA_REGISTRY_BASIC_AUTH_USER_INFO", k8sSecretName, "KAFKAPROPERTIES_SCHEMAPASSWORD"));
            envVars.add(EnvVar.fromSecret("CONNECT_KEY_CONVERTER_SCHEMA_REGISTRY_BASIC_AUTH_USER_INFO", k8sSecretName, "KAFKAPROPERTIES_SCHEMAPASSWORD"));

            envVars.add(new EnvVar("CONNECT_PLUGIN_PATH", "/usr/share/onibex/plugins,/usr/share/confluent-hub-components,/usr/share/java"));

            return envVars;
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class Port {
            public int containerPort;
            public Port(int port) {
                this.containerPort = port;
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        @JsonInclude(JsonInclude.Include.NON_NULL)
        static class EnvVar {
            public String name;
            public String value;
            public ValueFrom valueFrom;

            public EnvVar(String name, String value) {
                this.name = name;
                this.value = value;
            }

            public static EnvVar fromSecret(String envName, String secretName, String secretKey) {
                EnvVar env = new EnvVar();
                env.name = envName;
                env.valueFrom = new ValueFrom(secretName, secretKey);
                return env;
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        @JsonInclude(JsonInclude.Include.NON_NULL)
        static class ValueFrom {
            public SecretKeyRef secretKeyRef;

            public ValueFrom(String secretName, String key) {
                this.secretKeyRef = new SecretKeyRef(secretName, key);
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class SecretKeyRef {
            public String name;
            public String key;

            public SecretKeyRef(String name, String key) {
                this.name = name;
                this.key = key;
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class Resources {
            public ResourceRequests requests;
            public ResourceLimits limits;

            public Resources(String requestMemory, String requestCpu,
                             String limitMemory, String limitCpu) {
                this.requests = new ResourceRequests(requestMemory, requestCpu);
                this.limits = new ResourceLimits(limitMemory, limitCpu);
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class ResourceRequests {
            public String memory;
            public String cpu;

            public ResourceRequests(String memory, String cpu) {
                this.memory = memory;
                this.cpu = cpu;
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class ResourceLimits {
            public String memory;
            public String cpu;

            public ResourceLimits(String memory, String cpu) {
                this.memory = memory;
                this.cpu = cpu;
            }
        }
    }
}