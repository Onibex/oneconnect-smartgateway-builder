/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kafka-secrets")
public class KafkaSecretController {

    private final KafkaSecretService kafkaSecretService;

    @Autowired
    public KafkaSecretController(KafkaSecretService kafkaSecretService) {
        this.kafkaSecretService = kafkaSecretService;
    }

    @GetMapping
    public ResponseEntity<List<KafkaSecret>> getByUser(@RequestParam String companyEmail) {
        List<KafkaSecret> secrets = kafkaSecretService.getByCompanyEmail(companyEmail);
        return ResponseEntity.ok(secrets);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        kafkaSecretService.delete(id);
        return ResponseEntity.noContent().build();
    }
}