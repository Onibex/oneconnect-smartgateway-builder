/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

import com.onibex.oneconnect.builder.domain.workspace.model.WorkSpaceKafkaConfiguration;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;

public class CreateWorkSpaceResponse {

    String workspaceId;
    String workSpaceName;

    public CreateWorkSpaceResponse(Workspace workspace) {
        this.workspaceId = workspace.getWorkspaceId();
        this.workSpaceName = workspace.getTopicPrefix();
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public CreateWorkSpaceResponse() {
    }

    public String getWorkSpaceId() {
        return workspaceId;
    }

    public void setWorkSpaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getWorkSpaceName() {
        return workSpaceName;
    }

    public void setWorkSpaceName(String workSpaceName) {
        this.workSpaceName = workSpaceName;
    }
}
