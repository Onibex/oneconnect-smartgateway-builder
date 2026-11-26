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
import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Setter
public class WorkspaceDeploymentTemplate implements KubernetesManifest {

    private String apiVersion = "apps/v1";
    private String kind = "Deployment";
    private Metadata metadata;
    private Spec spec;

    public WorkspaceDeploymentTemplate(String deploymentType,
                                       String dockerImageVersion,
                                       String workspaceId,
                                       WorkspaceRequest workspaceRequest,
                                       WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest,
                                       String softtoken,
                                       String k8sSecretName,
                                       KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
        Metadata metadata = new Metadata(deploymentType,
                new Labels(deploymentType, workspaceId),
                workspaceId,
                kubernetesWorkSpaceProperties.getNamespace());
        this.metadata = metadata;
        this.spec = new Spec(
                workspaceRequest,
                workSpaceKafkaConfigurationRequest,
                metadata,
                deploymentType,
                dockerImageVersion,
                softtoken,
                workspaceId,
                k8sSecretName,
                kubernetesWorkSpaceProperties
        );
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Metadata {
        public Labels labels;
        public String name;
        public String namespace;

        public Metadata(String deploymentType, Labels labels,
                        String workspaceId, String deploymentnamespace) {
            this.labels = labels;
            this.name = workspaceId + "-" + deploymentType;
            this.namespace = deploymentnamespace;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Labels {
        public String oneconnect;
        public String app;

        public Labels(String deploymentType, String workspaceId) {
            this.oneconnect = workspaceId + "-" + deploymentType;
            this.app = deploymentType;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    class Spec {
        public int replicas;
        public Selector selector;
        public Template template;
        public String restartPolicy = "Always";

        public Spec(WorkspaceRequest workspaceRequest,
                    WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest,
                    Metadata metadata,
                    String deploymentType,
                    String dockerImageVersion,
                    String softtoken,
                    String workspaceId,
                    String k8sSecretName,
                    KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
            this.replicas = kubernetesWorkSpaceProperties.getWorkspaceReplicas();
            this.selector = new Selector(metadata.labels);
            this.template = new Template(
                    metadata,
                    workspaceRequest,
                    workSpaceKafkaConfigurationRequest,
                    deploymentType,
                    dockerImageVersion,
                    softtoken,
                    workspaceId,
                    k8sSecretName,
                    kubernetesWorkSpaceProperties
            );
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

        public Template(Metadata metadata,
                        WorkspaceRequest workspaceRequest,
                        WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest,
                        String deploymentType,
                        String dockerImageVersion,
                        String softtoken,
                        String workspaceId,
                        String k8sSecretName,
                        KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
            this.metadata = metadata;
            this.spec = new PodSpec(
                    workspaceRequest,
                    workSpaceKafkaConfigurationRequest,
                    metadata.name,
                    deploymentType,
                    dockerImageVersion,
                    softtoken,
                    workspaceId,
                    k8sSecretName,
                    kubernetesWorkSpaceProperties
            );
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    class PodSpec {
        public List<ImagePullSecrets> imagePullSecrets;
        public List<Container> containers;
        public List<Tolerations> tolerations;
        public Affinity affinity;

        public PodSpec(WorkspaceRequest workspaceRequest,
                       WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest,
                       String deploymentName,
                       String deploymentType,
                       String dockerImageVersion,
                       String softtoken,
                       String workspaceId,
                       String k8sSecretName,
                       KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {

            this.imagePullSecrets = new ArrayList<>();
            this.imagePullSecrets.add(new ImagePullSecrets("docker-hub-credentials"));

            this.containers = new ArrayList<>();
            this.containers.add(new Container(
                    "onibexenjoy/" + deploymentType + ":" + dockerImageVersion,
                    deploymentName,
                    workspaceRequest,
                    workSpaceKafkaConfigurationRequest,
                    softtoken,
                    deploymentType,
                    workspaceId,
                    k8sSecretName,
                    kubernetesWorkSpaceProperties
            ));

            this.tolerations = new ArrayList<>();
            if (kubernetesWorkSpaceProperties.getTolerations() != null) {
                for (KubernetesWorkSpaceProperties.Toleration toleration :
                        kubernetesWorkSpaceProperties.getTolerations()) {
                    if (toleration.getKey() != null && !toleration.getKey().isEmpty()
                            && toleration.getValue() != null
                            && !toleration.getValue().isEmpty()) {
                        this.tolerations.add(new Tolerations(
                                toleration.getKey(),
                                toleration.getOperator() != null
                                        ? toleration.getOperator() : "Equal",
                                toleration.getValue(),
                                toleration.getEffect() != null
                                        ? toleration.getEffect() : "NoSchedule"
                        ));
                    }
                }
            }

            if (kubernetesWorkSpaceProperties.getAffinity() != null
                    && kubernetesWorkSpaceProperties.getAffinity().getKey() != null
                    && !kubernetesWorkSpaceProperties.getAffinity().getKey().isEmpty()
                    && kubernetesWorkSpaceProperties.getAffinity().getOperator() != null
                    && !kubernetesWorkSpaceProperties.getAffinity().getOperator().isEmpty()
                    && kubernetesWorkSpaceProperties.getAffinity().getValue() != null
                    && !kubernetesWorkSpaceProperties.getAffinity().getValue().isEmpty()) {

                this.affinity = new Affinity(
                        kubernetesWorkSpaceProperties.getAffinity().getKey(),
                        kubernetesWorkSpaceProperties.getAffinity().getOperator(),
                        kubernetesWorkSpaceProperties.getAffinity().getValue()
                );
            }
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    class ImagePullSecrets {
        public String name;

        public ImagePullSecrets(String name) {
            this.name = name;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Container {
        public List<EnvVar> env;
        public String image;
        public String name;
        public Resources resources;

        public Container(String image,
                         String deploymentName,
                         WorkspaceRequest workspaceRequest,
                         WorkSpaceKafkaConfigurationRequest kafkaConfig,
                         String softtoken,
                         String deploymentType,
                         String workspaceId,
                         String k8sSecretName,
                         KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties) {
            this.name = deploymentName;
            this.image = image;
            this.env = buildEnvVars(workspaceRequest, kafkaConfig, softtoken,
                    deploymentType, kubernetesWorkSpaceProperties, workspaceId, k8sSecretName);

            WorkspaceRequest.Resources res = workspaceRequest.getResources();
            this.resources = new Resources(
                    res.getRequestsMemory(),
                    res.getRequestsCpu(),
                    res.getLimitsMemory(),
                    res.getLimitsCpu()
            );
        }

        private List<EnvVar> buildEnvVars(
                WorkspaceRequest workspaceRequest,
                WorkSpaceKafkaConfigurationRequest kafkaConfig,
                String softtoken,
                String deploymentType,
                KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties,
                String workspaceId,
                String k8sSecretName) {

            List<EnvVar> envVars = new ArrayList<>();

            envVars.add(new EnvVar("SAPPROPERTIES_CLIENT", workspaceRequest.getTopicPrefix()));
            envVars.add(new EnvVar("KAFKAPROPERTIES_TOPICPARTITIONS", String.valueOf(kafkaConfig.getPartition())));
            envVars.add(new EnvVar("KAFKAPROPERTIES_TOPICREPLICAS", String.valueOf(kafkaConfig.getReplicas())));
            envVars.add(new EnvVar("KAFKAPROPERTIES_RETENTIONTIME", String.valueOf(kafkaConfig.getRetention())));
            envVars.add(new EnvVar("SAPPROPERTIES_ENVIRONMENT", workspaceRequest.getSapEnvironment()));
            envVars.add(new EnvVar("SAPPROPERTIES_PASSWORD", workspaceRequest.getOneConnectPassword()));
            envVars.add(new EnvVar("SAPPROPERTIES_USER", workspaceRequest.getOneConnectUser()));
            envVars.add(new EnvVar("KAFKAPROPERTIES_DEPLOYMENTTYPE", kafkaConfig.getDeploymentType()));
            envVars.add(new EnvVar("ONECONNECT_SOFTSECURITYTOKEN", softtoken));
            envVars.add(new EnvVar("ONECONNECT_FLAG_LOGS", "ENABLE"));
            envVars.add(new EnvVar("ONECONNECT_FLAG_METRICS", "ENABLE"));
            envVars.add(new EnvVar("TIME_BATCH", "100"));
            envVars.add(new EnvVar("ONECONNECT_WORKSPACE_ID", workspaceId));

            envVars.add(new EnvVar("OTEL_RESOURCE_ATTRIBUTES", "service.namespace=etl,service.version=0.2.3"));
            envVars.add(new EnvVar("OTEL_EXPORTER_OTLP_ENDPOINT", kubernetesWorkSpaceProperties.getOtelurl()));
            envVars.add(new EnvVar("OTEL_TRACES_SAMPLER", "parentbased_traceidratio"));
            envVars.add(new EnvVar("OTEL_TRACES_SAMPLER_ARG", "1.0"));
            envVars.add(new EnvVar("OTEL_METRICS_EXPORTER", "otlp"));
            envVars.add(new EnvVar("OTEL_LOGS_EXPORTER", "otlp"));

            envVars.add(EnvVar.fromSecret("KAFKAPROPERTIES_BOOTSTRAPADDRESS", k8sSecretName, "KAFKAPROPERTIES_BOOTSTRAPADDRESS"));
            envVars.add(EnvVar.fromSecret("KAFKAPROPERTIES_SASLUSER", k8sSecretName, "KAFKAPROPERTIES_SASLUSER"));
            envVars.add(EnvVar.fromSecret("KAFKAPROPERTIES_SASLPASSWORD", k8sSecretName, "KAFKAPROPERTIES_SASLPASSWORD"));
            envVars.add(EnvVar.fromSecret("KAFKAPROPERTIES_SECURITYPROTOCOL", k8sSecretName, "KAFKAPROPERTIES_SECURITYPROTOCOL"));

            if (deploymentType.equalsIgnoreCase("consumer")) {
                envVars.add(new EnvVar("OTEL_SERVICE_NAME", "onibex-smartgateway-consumer-" + workspaceId));
                envVars.add(new EnvVar("KAFKAPROPERTIES_GROUPID",
                        workspaceRequest.getTopicPrefix() + "_" + workspaceRequest.getSapEnvironment()));
                envVars.add(EnvVar.fromSecret("KAFKAPROPERTIES_SCHEMAREGISTRYURL", k8sSecretName, "KAFKAPROPERTIES_SCHEMAREGISTRYURL"));
                envVars.add(EnvVar.fromSecret("KAFKAPROPERTIES_SCHEMAPASSWORD", k8sSecretName, "KAFKAPROPERTIES_SCHEMAPASSWORD"));
                envVars.add(new EnvVar("KAFKAPROPERTIES_SCHEMAUSER", "USER_INFO"));
                envVars.add(new EnvVar("ONECONNECT_METRICS_URL",
                        "http://metrics.oneconnect.svc.cluster.local:7070/metrics/reporter/controller/upsertCalculateTopicMetricList"));
                envVars.add(new EnvVar("CONSUMER_FIXEDRATE_POLLTOPIC", "100"));
                envVars.add(new EnvVar("CONSUMER_FIXEDRATE_PUSHMETRICS", "10000"));
                envVars.add(new EnvVar("ONECONNECT_LOGS_URL_CONSUMER",
                        "http://logs.oneconnect.svc.cluster.local:7072/logs/reporter/controller-logs/logs-consumer"));
                envVars.add(new EnvVar("SPRING_TASK_SCHEDULING_POOL_SIZE", "2"));

            } else if (deploymentType.equalsIgnoreCase("producer")) {
                envVars.add(new EnvVar("OTEL_SERVICE_NAME", "onibex-smartgateway-producer-" + workspaceId));
                envVars.add(new EnvVar("ONECONNECT_METRICS_URL",
                        "http://metrics.oneconnect.svc.cluster.local:7070/metrics/reporter/controller/updateMetrics"));
                envVars.add(new EnvVar("ONECONNECT_LOGS_URL_PRODUCER",
                        "http://logs.oneconnect.svc.cluster.local:7072/logs/reporter/controller-logs/logs-producer"));
                envVars.add(new EnvVar("SERVER_PORT", "8080"));
            }

            return envVars;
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

    @Getter
    @NoArgsConstructor
    @Setter
    public class Tolerations {
        private String key;
        private String operator;
        private String value;
        private String effect;

        public Tolerations(String key, String operator,
                           String value, String effect) {
            this.key = key;
            this.operator = operator;
            this.value = value;
            this.effect = effect;
        }
    }

    @Getter
    @NoArgsConstructor
    @Setter
    static class Affinity {
        private NodeAffinity nodeAffinity;

        public Affinity(String key, String operator, String value) {
            this.nodeAffinity = new NodeAffinity(key, operator, value);
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class NodeAffinity {
            private RequiredDuringSchedulingIgnoredDuringExecution
                    requiredDuringSchedulingIgnoredDuringExecution;

            public NodeAffinity(String key, String operator, String value) {
                this.requiredDuringSchedulingIgnoredDuringExecution =
                        new RequiredDuringSchedulingIgnoredDuringExecution(
                                key, operator, value);
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class RequiredDuringSchedulingIgnoredDuringExecution {
            private List<NodeSelectorTerms> nodeSelectorTerms;

            public RequiredDuringSchedulingIgnoredDuringExecution(
                    String key, String operator, String value) {
                this.nodeSelectorTerms = new ArrayList<>();
                this.nodeSelectorTerms.add(
                        new NodeSelectorTerms(key, operator, value));
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class NodeSelectorTerms {
            private List<MatchExpression> matchExpressions;

            public NodeSelectorTerms(String key, String operator,
                                     String value) {
                this.matchExpressions = new ArrayList<>();
                this.matchExpressions.add(
                        new MatchExpression(key, operator, value));
            }
        }

        @Getter
        @NoArgsConstructor
        @Setter
        static class MatchExpression {
            private String key;
            private String operator;
            private List<String> values;

            public MatchExpression(String key, String operator,
                                   String value) {
                this.key = key;
                this.operator = operator;
                this.values = new ArrayList<>();
                this.values.add(value);
            }
        }
    }
}