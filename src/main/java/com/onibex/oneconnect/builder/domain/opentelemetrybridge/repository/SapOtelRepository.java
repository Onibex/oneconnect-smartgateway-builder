/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.opentelemetrybridge.repository;

import com.onibex.oneconnect.builder.domain.opentelemetrybridge.model.SapOtelBridge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SapOtelRepository extends JpaRepository<SapOtelBridge, String> {
    List<SapOtelBridge> findAllByUsername(String username);
    SapOtelBridge findByWorkspaceId(String workspaceId);
}
