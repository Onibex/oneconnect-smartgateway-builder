/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service;

import com.onibex.oneconnect.builder.domain.workspace.dto.WorkspaceInfoDto;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ObtainEmailService {

    private WorkspaceRepository workspaceRepository;

    @Autowired
    public ObtainEmailService(WorkspaceRepository workspaceRepository) {
        this.workspaceRepository = workspaceRepository;
    }

    public WorkspaceInfoDto getWorkspaceInfo(String workspaceId) {
        Workspace workspace = workspaceRepository.findAllByWorkspaceId(workspaceId);

        if (workspace != null) {
            WorkspaceInfoDto workspaceInfoDTO = new WorkspaceInfoDto();
            workspaceInfoDTO.setCompanyEmail(workspace.getCompanyEmail());
            workspaceInfoDTO.setTopicPrefix(workspace.getTopicPrefix());
            return workspaceInfoDTO;
        } else {
            return null;
        }
    }

    public void deleteWorkspaceByEmail(String email) {
        workspaceRepository.deleteByCompanyEmail(email);
    }


    public List<Workspace> updateCompanyEmail(String oldEmail, String newEmail) {
        List<Workspace> workspaces = workspaceRepository.findByCompanyEmail(oldEmail);
        if (workspaces.isEmpty()) {
            throw new RuntimeException("No workspaces found for the given email.");
        }

        for (Workspace existingWorkspace : workspaces) {
            existingWorkspace.setCompanyEmail(newEmail);
            workspaceRepository.save(existingWorkspace);
        }

        return workspaces;
    }

}