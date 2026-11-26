/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.rest.request.SapOtelRequest;
import com.onibex.oneconnect.builder.app.rest.response.SapOtelResponse;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.service.SapOtelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sap-otel-bridge")
public class SapOtelBridgeController {

    private final SapOtelService sapOtelService;

    @Autowired
    public SapOtelBridgeController(SapOtelService sapOtelService) {
        this.sapOtelService = sapOtelService;
    }

    @PostMapping
    public ResponseEntity<SapOtelResponse> createSapOtelBridge(@Valid @RequestBody SapOtelRequest sapOtelRequest) {
        SapOtelResponse response = sapOtelService.create(sapOtelRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<List<SapOtelResponse>> getAllSapOtelByEmail(@PathVariable("email") String email) {
        List<SapOtelResponse> sapOtelResponseList = sapOtelService.getAllSapOtelByEmail(email);
        return ResponseEntity.ok(sapOtelResponseList);
    }

    @GetMapping("/{sapOtelId}")
    public ResponseEntity<SapOtelResponse> getSapOtelById(@PathVariable("sapOtelId") String sapOtelId) {
        SapOtelResponse sapOtelResponse = sapOtelService.getSapOtelById(sapOtelId);
        return ResponseEntity.ok(sapOtelResponse);
    }

    @GetMapping("/{sapOtelId}/uri")
    public ResponseEntity<String> getUri(@PathVariable("sapOtelId") String sapOtelId) {
        return ResponseEntity.ok(sapOtelService.getUrl(sapOtelId));
    }

    @DeleteMapping("/{sapOtelId}")
    public ResponseEntity<Void> deleteSapOtel(@PathVariable("sapOtelId") String sapOtelId) {
        Boolean deleted = sapOtelService.delete(sapOtelId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/getbyworkspaceid/{workspaceId}")
    public ResponseEntity<SapOtelResponse> getByWorkspaceId(@PathVariable("workspaceId") String workspaceId) {
        SapOtelResponse sapOtelResponse = sapOtelService.getSapOtelByWorkspaceId(workspaceId);
        return ResponseEntity.ok(sapOtelResponse);
    }
}