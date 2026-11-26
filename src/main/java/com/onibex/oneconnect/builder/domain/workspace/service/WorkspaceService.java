/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service;

import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.app.rest.response.CreateWorkSpaceResponse;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpaceKafkaConfigurationData;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpacesData;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkSpaceKafkaConfiguration;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public interface WorkspaceService {

     CreateWorkSpaceResponse create(WorkspaceRequest workspaceRequest );


     List<Workspace> getWorkspacesByCompanyEmail(String companyEmail);
     Workspace getWorkspace(String workspaceId);
     List<WorkSpacesData> getWorkspacesRequest(String companyEmail);
     WorkSpacesData getWorkspaceRequest(String workspaceId);
     String getUrl(String workspaceId);
     void delete(String workspaceId);

}
