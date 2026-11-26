/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.repository;

import com.onibex.oneconnect.builder.domain.asksap.model.AskSap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AskSapRepository extends JpaRepository<AskSap, String> {

    AskSap findByAskSapId(String askSapId);
    AskSap findByWorkspaceId(String workspaceId);
    List<AskSap> findAllByCompanyEmail(String companyEmail);
    List<AskSap> findAllByKafkaSecretId(String kafkaSecretId);

    @Transactional
    void deleteByAskSapId(String askSapId);
}
