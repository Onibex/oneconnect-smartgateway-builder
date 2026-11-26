/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.repository;

import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, String> {

    List<Workspace> findAllByCompanyEmail(String companyEmail);
    Workspace findAllByWorkspaceId(String workspaceId);
    @Transactional
    void deleteByCompanyEmail(String email);
    @Transactional
    void deleteByWorkspaceId(String workspaceId);

    List<Workspace> findAllByKafkaSecretId(String kafkaSecretId);
    List<Workspace> findByCompanyEmail(String companyEmail);
}
