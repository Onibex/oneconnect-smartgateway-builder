/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "kubernetes")
public class KubernetesWorkSpaceProperties {


    private String namespace;
    private List<Toleration> tolerations;
    private Affinity affinity;
    private String otelurl;
    private String maxWorkspaces;
    private String workspaceReplicas;

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public List<Toleration> getTolerations() {
        return tolerations;
    }

    public void setTolerations(List<Toleration> tolerations) {
        this.tolerations = tolerations;
    }

    public Affinity getAffinity() {
        return affinity;
    }

    public void setAffinity(Affinity affinity) {
        this.affinity = affinity;
    }

    public String getOtelurl() {
        return otelurl;
    }

    public void setOtelurl(String otelurl) {
        this.otelurl = otelurl;
    }

    public int getMaxWorkspaces() {
        try {
            double parsedValue = Math.floor(Double.parseDouble(this.maxWorkspaces));

            if (parsedValue < 0) {
                return 0;
            }
            return (int) parsedValue;

        } catch (NumberFormatException | NullPointerException e) {
            return 0;
        }
    }

    public void setMaxWorkspaces(String maxWorkspaces) {
        this.maxWorkspaces = maxWorkspaces;
    }

    public int getWorkspaceReplicas() {
        final int MIN_REPLICAS = 1;
        final int MAX_REPLICAS = 20; // Límite de seguridad configurable

        try {
            double parsedValue = Math.floor(Double.parseDouble(this.workspaceReplicas));
            int intValue = (int) parsedValue;

            if (intValue < MIN_REPLICAS) {
                return MIN_REPLICAS;
            }
            if (intValue > MAX_REPLICAS) {
                return MAX_REPLICAS;
            }

            return intValue;

        } catch (NumberFormatException | NullPointerException e) {
            return MIN_REPLICAS;
        }

    }

    public void setWorkspaceReplicas(String workspaceReplicas) {
        this.workspaceReplicas = workspaceReplicas;
    }
    // Inner Classes

    public static class Toleration {
        private String key;
        private String operator;
        private String value;
        private String effect;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getOperator() {
            return operator;
        }

        public void setOperator(String operator) {
            this.operator = operator;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getEffect() {
            return effect;
        }

        public void setEffect(String effect) {
            this.effect = effect;
        }
    }

    public static class Affinity {
        private String key;
        private String operator;
        private String value;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getOperator() {
            return operator;
        }

        public void setOperator(String operator) {
            this.operator = operator;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}
