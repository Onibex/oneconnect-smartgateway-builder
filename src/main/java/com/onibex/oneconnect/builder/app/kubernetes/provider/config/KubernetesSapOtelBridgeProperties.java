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

@Configuration
@ConfigurationProperties(prefix = "sapotelbridge")
public class KubernetesSapOtelBridgeProperties {

    private String version;
    private String namespace;
    private String otelurl;
    private String otelenabled;
    private String logsenabled;
    private String logsurl;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getOtelurl() {
        return otelurl;
    }

    public void setOtelurl(String otelurl) {
        this.otelurl = otelurl;
    }

    public String getOtelenabled() {
        return otelenabled;
    }

    public void setOtelenabled(String otelenabled) {
        this.otelenabled = otelenabled;
    }

    public String getLogsenabled() {
        return logsenabled;
    }

    public void setLogsenabled(String logsenabled) {
        this.logsenabled = logsenabled;
    }

    public String getLogsurl() {
        return logsurl;
    }

    public void setLogsurl(String logsurl) {
        this.logsurl = logsurl;
    }
}
