/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.kafka.client.service.KafkaHealthCheckService;
import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.response.ConnectionTestResult;
import com.onibex.oneconnect.builder.domain.workspace.service.WorkSpaceKafkaConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workspaceconfiguration")
public class WorkSpaceKafkaConfigurationController {

    WorkSpaceKafkaConfigurationService workSpaceConfigurationService;
    KafkaHealthCheckService kafkaHealthCheck;

    @Autowired
    public WorkSpaceKafkaConfigurationController(WorkSpaceKafkaConfigurationService workSpaceConfigurationService, KafkaHealthCheckService kafkaHealthCheck) {
        this.workSpaceConfigurationService = workSpaceConfigurationService;
        this.kafkaHealthCheck = kafkaHealthCheck;
    }

    @PostMapping("/testConnections")
    public ResponseEntity<ConnectionTestResult> testConnections(
            @RequestBody WorkSpaceKafkaConfigurationRequest request) {

        int kafkaOk  = kafkaHealthCheck.testKafkaConnection(request);
        int schemaOk = kafkaHealthCheck.testSchemaRegistryConnection(request);

        ConnectionTestResult result = new ConnectionTestResult(schemaOk, kafkaOk);
        return ResponseEntity.ok(result);
    }

}
