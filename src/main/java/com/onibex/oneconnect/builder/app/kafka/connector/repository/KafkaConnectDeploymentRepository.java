/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.repository;

import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnectDeployment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KafkaConnectDeploymentRepository extends JpaRepository<KafkaConnectDeployment, String> {

    Optional<KafkaConnectDeployment> findByWorkspaceId(String workspaceId);
    
    List<KafkaConnectDeployment> findAllByCompanyEmail(String companyEmail);
    
    boolean existsByWorkspaceId(String workspaceId);
}
