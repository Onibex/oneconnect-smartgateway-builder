/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.repository;

import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KafkaConnectorRepository extends JpaRepository<KafkaConnector, String> {

    List<KafkaConnector> findAllByWorkspaceId(String workspaceId);

    List<KafkaConnector> findAllByCompanyEmail(String companyEmail);

    Optional<KafkaConnector> findByConnectorName(String connectorName);

    boolean existsByConnectorName(String connectorName);

    List<KafkaConnector> findAllByKafkaSecretId(String kafkaSecretId);
}