/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/versions")
public class VersionController {

    @Value("${sapotelbridge.version}")
    private String sapOtelBridgeVersion;

    @Value("${docker.image.version.producer}")
    private String producerVersion;

    @Value("${docker.image.version.consumer}")
    private String consumerVersion;

    @GetMapping
    public Map<String, String> getVersions() {
        Map<String, String> versions = new HashMap<>();
        versions.put("sapotelbridge", sapOtelBridgeVersion);
        versions.put("producer", producerVersion);
        versions.put("consumer", consumerVersion);
        return versions;
    }
}
