/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service;

import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpaceKafkaConfigurationData;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkSpaceKafkaConfiguration;

public interface WorkSpaceKafkaConfigurationService {
    WorkSpaceKafkaConfiguration createWorkSpaceKafkaConfiguration(String workspaceId, WorkSpaceKafkaConfigurationRequest workSpaceKafkaConfigurationRequest);
    WorkSpaceKafkaConfigurationData getConfigurationByWorkSpaceId(String workspaceId);
    void deleteConfigurationByWorkspaceId(String workspaceId);
}
