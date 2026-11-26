/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.rest.request.AskSapRequest;
import com.onibex.oneconnect.builder.app.rest.response.AskSapData;
import com.onibex.oneconnect.builder.app.rest.response.CreateAskSapResponse;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/asksap")
public class AskSapController {

    private final AskSapService askSapService;

    public AskSapController(AskSapService askSapService) {
        this.askSapService = askSapService;
    }

    @PostMapping
    public ResponseEntity<CreateAskSapResponse> createAskSap(@Valid @RequestBody AskSapRequest request) {
        return new ResponseEntity<>(askSapService.create(request), HttpStatus.CREATED);
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<AskSapData> getByWorkspaceId(@PathVariable String workspaceId) {
        return ResponseEntity.ok(askSapService.getByWorkspaceId(workspaceId));
    }

    @GetMapping("/{askSapId}/uri")
    public ResponseEntity<String> getUri(@PathVariable String askSapId) {
        return ResponseEntity.ok(askSapService.getUrl(askSapId));
    }

    @DeleteMapping("/{askSapId}")
    public ResponseEntity<Void> deleteAskSap(@PathVariable String askSapId) {
        askSapService.delete(askSapId);
        return ResponseEntity.noContent().build();
    }
}
