/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.service;

import com.onibex.oneconnect.builder.app.rest.request.AskSapKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSapKafkaConfiguration;

public interface AskSapKafkaConfigurationService {

    AskSapKafkaConfiguration createAskSapKafkaConfiguration(String askSapId, AskSapKafkaConfigurationRequest request, String deploymentType);

    AskSapKafkaConfiguration getConfigurationByAskSapId(String askSapId);

    void deleteConfigurationByAskSapId(String askSapId);
}
