/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.service;

import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnector;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectDeploymentRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectorRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectorRequest;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotAllowException;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaConnectServiceTest {

    @Mock
    private KafkaConnectorRepository kafkaConnectorRepository;

    @Mock
    private KafkaSecretRepository kafkaSecretRepository;

    @Mock
    private KafkaSecretService kafkaSecretService;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private KubernetesProvider kubernetesProvider;

    @Mock
    private KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;

    @Mock
    private KafkaConnectDeploymentRepository kafkaConnectDeploymentRepository;

    @InjectMocks
    private KafkaConnectService service;

    private KafkaConnectorRequest request;

    @BeforeEach
    void setUp() {
        request = new KafkaConnectorRequest();
        request.setConnectorName("sink-1");
        request.setWorkspaceId("ws-1");
        request.setKafkaSecretId("secret-1");
        request.setConfig(Map.of("connector.class", "io.example.SinkConnector"));

        Workspace workspace = new Workspace();
        workspace.setWorkspaceId("ws-1");
        workspace.setCompanyEmail("poc@onibex.com");

        KafkaSecret kafkaSecret = new KafkaSecret();
        kafkaSecret.setId("secret-1");
        kafkaSecret.setCompanyEmail("poc@onibex.com");
        kafkaSecret.setSecretName("default-local-kafka");
        kafkaSecret.setDisplayName("Default Local Kafka");

        when(workspaceRepository.findAllByWorkspaceId("ws-1")).thenReturn(workspace);
        when(kafkaSecretRepository.findById("secret-1")).thenReturn(Optional.of(kafkaSecret));
        doThrow(new NotAllowException("missing secret", HttpStatus.CONFLICT))
                .when(kafkaSecretService).requireSecretInCluster(kafkaSecret);
    }

    @Test
    void createConnector_ThrowsWhenK8sSecretIsMissing() {
        when(kafkaConnectorRepository.existsByConnectorName("sink-1")).thenReturn(false);

        assertThrows(NotAllowException.class, () -> service.createConnector(request));

        verify(kafkaConnectorRepository, never()).save(any());
        verifyNoInteractions(kubernetesProvider, kafkaConnectDeploymentRepository);
    }

    @Test
    void updateConnector_ThrowsWhenK8sSecretIsMissing() {
        KafkaConnector existing = new KafkaConnector();
        existing.setId("conn-1");
        existing.setWorkspaceId("ws-1");
        when(kafkaConnectorRepository.findById("conn-1")).thenReturn(Optional.of(existing));

        assertThrows(NotAllowException.class, () -> service.updateConnector("conn-1", request));

        verify(kafkaConnectorRepository, never()).save(any());
        verifyNoInteractions(kubernetesProvider, kafkaConnectDeploymentRepository);
    }
}
