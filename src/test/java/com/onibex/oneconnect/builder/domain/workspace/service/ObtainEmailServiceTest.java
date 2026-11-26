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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtainEmailServiceTest {

    @Mock
    private WorkspaceRepository workspaceRepository;

    @InjectMocks
    private ObtainEmailService service;

    @Test
    void getWorkspaceInfo_devuelveEmailYTopicPrefix() {
        Workspace workspace = new Workspace();
        workspace.setCompanyEmail("ops@example.com");
        workspace.setTopicPrefix("acme");
        when(workspaceRepository.findAllByWorkspaceId("ws1")).thenReturn(workspace);

        WorkspaceInfoDto info = service.getWorkspaceInfo("ws1");

        assertEquals("ops@example.com", info.getCompanyEmail());
        assertEquals("acme", info.getTopicPrefix());
    }

    @Test
    void getWorkspaceInfo_workspaceInexistente_devuelveNull() {
        when(workspaceRepository.findAllByWorkspaceId("nope")).thenReturn(null);

        assertNull(service.getWorkspaceInfo("nope"));
    }
}
