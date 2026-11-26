/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service.impl;

import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpaceKafkaConfigurationData;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkSpaceKafkaConfiguration;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkSpaceKafkaConfigurationRepository;
import com.onibex.oneconnect.builder.domain.workspace.service.WorkSpaceKafkaConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class WorkSpaceKafkaConfigurationServiceImpl implements WorkSpaceKafkaConfigurationService {

    private final WorkSpaceKafkaConfigurationRepository workSpaceKafkaConfigurationRepository;

    @Autowired
    public WorkSpaceKafkaConfigurationServiceImpl(WorkSpaceKafkaConfigurationRepository workSpaceKafkaConfigurationRepository) {
        this.workSpaceKafkaConfigurationRepository = workSpaceKafkaConfigurationRepository;
    }

    public WorkSpaceKafkaConfiguration createWorkSpaceKafkaConfiguration(String workspaceId, WorkSpaceKafkaConfigurationRequest workSpaceConfigurationRequest){
        WorkSpaceKafkaConfiguration workSpaceConfiguration = workSpaceKafkaConfigurationRepository.save(new WorkSpaceKafkaConfiguration(workspaceId, workSpaceConfigurationRequest));
        return workSpaceConfiguration;
    }

    public WorkSpaceKafkaConfigurationData getConfigurationByWorkSpaceId(String workspaceId) {
        WorkSpaceKafkaConfiguration workSpaceConfiguration = this.workSpaceKafkaConfigurationRepository.findByWorkspaceId(workspaceId);
        if(workSpaceConfiguration!=null){
            return new WorkSpaceKafkaConfigurationData(workSpaceConfiguration);

        }else{
            return null;
        }
    }

    public void deleteConfigurationByWorkspaceId(String workspaceId){
        workSpaceKafkaConfigurationRepository.deleteByWorkspaceId(workspaceId);
    }


}
