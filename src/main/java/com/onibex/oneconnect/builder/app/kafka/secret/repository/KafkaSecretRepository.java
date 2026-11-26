/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.secret.repository;

import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KafkaSecretRepository extends JpaRepository<KafkaSecret, String> {
    List<KafkaSecret> findAllByCompanyEmail(String companyEmail);
    Optional<KafkaSecret> findByCompanyEmailAndSecretName(String companyEmail, String secretName);
    boolean existsByCompanyEmailAndSecretName(String companyEmail, String secretName);
}