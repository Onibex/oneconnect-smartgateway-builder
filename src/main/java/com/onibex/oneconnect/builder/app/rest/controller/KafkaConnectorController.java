/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.kafka.connector.service.KafkaConnectService;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectorRequest;
import com.onibex.oneconnect.builder.app.rest.response.KafkaConnectorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kafka-connectors")
public class KafkaConnectorController {

    private final KafkaConnectService kafkaConnectService;

    @Autowired
    public KafkaConnectorController(KafkaConnectService kafkaConnectService) {
        this.kafkaConnectService = kafkaConnectService;
    }

    @PostMapping
    public ResponseEntity<KafkaConnectorResponse> createConnector(@RequestBody KafkaConnectorRequest request) {
        KafkaConnectorResponse response = kafkaConnectService.createConnector(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{connectorId}")
    public ResponseEntity<Void> deleteConnector(@PathVariable String connectorId) {
        kafkaConnectService.deleteConnector(connectorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<KafkaConnectorResponse>> getConnectorsByWorkspace(@PathVariable String workspaceId) {
        List<KafkaConnectorResponse> connectors = kafkaConnectService.getConnectorsByWorkspaceId(workspaceId);
        return ResponseEntity.ok(connectors);
    }

    @GetMapping("/user")
    public ResponseEntity<List<KafkaConnectorResponse>> getConnectorsByUser(@RequestParam String companyEmail) {
        List<KafkaConnectorResponse> connectors = kafkaConnectService.getConnectorsByCompanyEmail(companyEmail);
        return ResponseEntity.ok(connectors);
    }

    @GetMapping("/{connectorId}")
    public ResponseEntity<KafkaConnectorResponse> getConnectorById(@PathVariable String connectorId) {
        KafkaConnectorResponse connector = kafkaConnectService.getConnectorById(connectorId);
        return ResponseEntity.ok(connector);
    }

    @PostMapping("/{connectorId}/restart")
    public ResponseEntity<Void> restartConnector(@PathVariable String connectorId) {
        kafkaConnectService.restartConnector(connectorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{connectorName}/status")
    public ResponseEntity<String> getConnectorStatus(@PathVariable String connectorName) {
        String status = kafkaConnectService.getConnectorStatus(connectorName);
        return ResponseEntity.ok(status);
    }

    @PutMapping("/{connectorId}")
    public ResponseEntity<KafkaConnectorResponse> updateConnector(
            @PathVariable String connectorId,
            @RequestBody KafkaConnectorRequest request) {
        KafkaConnectorResponse response = kafkaConnectService.updateConnector(connectorId, request);
        return ResponseEntity.ok(response);
    }
}