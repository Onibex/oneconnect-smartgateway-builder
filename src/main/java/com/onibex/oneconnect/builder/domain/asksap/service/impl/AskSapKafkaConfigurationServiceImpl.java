/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.service.impl;

import com.onibex.oneconnect.builder.app.rest.request.AskSapKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSapKafkaConfiguration;
import com.onibex.oneconnect.builder.domain.asksap.repository.AskSapKafkaConfigurationRepository;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapKafkaConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AskSapKafkaConfigurationServiceImpl implements AskSapKafkaConfigurationService {

    private final AskSapKafkaConfigurationRepository askSapKafkaConfigurationRepository;

    @Autowired
    public AskSapKafkaConfigurationServiceImpl(AskSapKafkaConfigurationRepository askSapKafkaConfigurationRepository) {
        this.askSapKafkaConfigurationRepository = askSapKafkaConfigurationRepository;
    }

    @Override
    public AskSapKafkaConfiguration createAskSapKafkaConfiguration(String askSapId, AskSapKafkaConfigurationRequest request, String deploymentType) {
        return askSapKafkaConfigurationRepository.save(new AskSapKafkaConfiguration(askSapId, request, deploymentType));
    }

    @Override
    public AskSapKafkaConfiguration getConfigurationByAskSapId(String askSapId) {
        return askSapKafkaConfigurationRepository.findByAskSapId(askSapId);
    }

    @Override
    public void deleteConfigurationByAskSapId(String askSapId) {
        askSapKafkaConfigurationRepository.deleteByAskSapId(askSapId);
    }
}
