/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service.impl;

import com.onibex.oneconnect.builder.app.rest.request.WorkspaceAccessRequest;
import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkspaceAccess;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceAccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkspaceAccessService {
    private final WorkspaceAccessRepository workspaceAccessRepository;

    @Autowired
    public WorkspaceAccessService(WorkspaceAccessRepository workspaceAccessRepository) {
        this.workspaceAccessRepository = workspaceAccessRepository;
    }

    @Transactional
    public void addEmailAccess(WorkspaceAccessRequest workspaceAccessRequest){
        WorkspaceAccess newAccess = new WorkspaceAccess(workspaceAccessRequest.getWorkspaceId(), workspaceAccessRequest.getEmail());
        workspaceAccessRepository.save(newAccess);
    }

    public List<WorkspaceAccess> findAllByEmail(String email){
        return workspaceAccessRepository.findAllByUserEmail(email);
    }

    public List<WorkspaceAccess> findAllByWorkspaceId(String workspaceId){
        return workspaceAccessRepository.findAllByWorkspaceId(workspaceId);
    }

    public void deleteUserById(String id){
         workspaceAccessRepository.deleteById(id);
    }
}
