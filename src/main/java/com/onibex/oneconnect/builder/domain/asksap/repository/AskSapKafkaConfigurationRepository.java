/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.repository;

import com.onibex.oneconnect.builder.domain.asksap.model.AskSapKafkaConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface AskSapKafkaConfigurationRepository extends JpaRepository<AskSapKafkaConfiguration, String> {

    AskSapKafkaConfiguration findByAskSapId(String askSapId);

    @Transactional
    void deleteByAskSapId(String askSapId);
}
