/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.dto;

public class WorkspaceInfoDto {
    private String companyEmail;
    private String topicPrefix;

    public String getCompanyEmail(){
        return this.companyEmail;
    }
    public void setCompanyEmail(String companyEmail){
        this.companyEmail = companyEmail;
    }
    public String getTopicPrefix(){
        return this.topicPrefix;
    }
    public void setTopicPrefix(String topicPrefix){
        this.topicPrefix = topicPrefix;
    }
}
