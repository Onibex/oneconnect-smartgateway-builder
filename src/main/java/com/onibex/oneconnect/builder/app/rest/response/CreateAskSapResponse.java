/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

import com.onibex.oneconnect.builder.domain.asksap.model.AskSap;

public class CreateAskSapResponse {

    private String askSapId;
    private String askSapName;

    public CreateAskSapResponse() {
    }

    public CreateAskSapResponse(AskSap askSap) {
        this.askSapId = askSap.getAskSapId();
        this.askSapName = askSap.getTopicPrefix();
    }

    public String getAskSapId() {
        return askSapId;
    }

    public void setAskSapId(String askSapId) {
        this.askSapId = askSapId;
    }

    public String getAskSapName() {
        return askSapName;
    }

    public void setAskSapName(String askSapName) {
        this.askSapName = askSapName;
    }
}
