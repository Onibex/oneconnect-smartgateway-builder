/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.repository;

import com.onibex.oneconnect.builder.domain.workspace.model.WorkspaceAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface WorkspaceAccessRepository extends JpaRepository<WorkspaceAccess, String> {
    List<WorkspaceAccess> findAllByUserEmail(String userEmail);
    List<WorkspaceAccess> findAllByWorkspaceId(String workspaceId);

    void deleteByUserEmail(String userEmail);
    void deleteByWorkspaceId(String workspaceId);

}
