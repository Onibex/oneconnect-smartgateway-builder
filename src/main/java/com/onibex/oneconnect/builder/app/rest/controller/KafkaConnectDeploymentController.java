/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.kafka.connector.service.KafkaConnectDeploymentService;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectDeploymentRequest;
import com.onibex.oneconnect.builder.app.rest.response.KafkaConnectDeploymentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/kafka-connect-deployment")
public class KafkaConnectDeploymentController {

    private final KafkaConnectDeploymentService deploymentService;

    public KafkaConnectDeploymentController(KafkaConnectDeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @PostMapping
    public ResponseEntity<KafkaConnectDeploymentResponse> createDeployment(@RequestBody KafkaConnectDeploymentRequest request) {
        KafkaConnectDeploymentResponse response = deploymentService.deployKafkaConnect(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{workspaceId}")
    public ResponseEntity<KafkaConnectDeploymentResponse> getDeploymentStatus(@PathVariable String workspaceId) {
        KafkaConnectDeploymentResponse response = deploymentService.getDeploymentByWorkspaceId(workspaceId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeployment(@PathVariable String id) {
        deploymentService.deleteDeployment(id);
        return ResponseEntity.noContent().build();
    }
}
