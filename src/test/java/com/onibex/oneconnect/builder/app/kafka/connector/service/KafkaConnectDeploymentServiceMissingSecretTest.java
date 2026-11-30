/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.service;

import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectDeploymentRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectorRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesKafkaConnectProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.AkhqConfigService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeKafkaConnectService;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectDeploymentRequest;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotAllowException;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Kept apart from KafkaConnectDeploymentServiceTest: its shared setUp stubs are not used on
 * this early-failure path and strict stubbing would reject them.
 */
@ExtendWith(MockitoExtension.class)
class KafkaConnectDeploymentServiceMissingSecretTest {

    @Mock
    private KafkaConnectDeploymentRepository repository;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private KafkaSecretRepository kafkaSecretRepository;

    @Mock
    private KafkaSecretService kafkaSecretService;

    @Mock
    private KafkaConnectorRepository kafkaConnectorRepository;

    @Mock
    private KubeKafkaConnectService kubeKafkaConnectService;

    @Mock
    private AkhqConfigService akhqConfigService;

    @Mock
    private KubernetesKafkaConnectProperties kafkaConnectProperties;

    @Mock
    private KubernetesProvider kubernetesProvider;

    @Mock
    private KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;

    @InjectMocks
    private KafkaConnectDeploymentService service;

    @Test
    void deployKafkaConnect_ThrowsWhenK8sSecretIsMissing() {
        KafkaConnectDeploymentRequest request = new KafkaConnectDeploymentRequest();
        request.setWorkspaceId("ws-123");
        request.setKafkaSecretId("secret-456");

        Workspace workspace = new Workspace();
        workspace.setCompanyEmail("test@onibex.com");

        KafkaSecret kafkaSecret = new KafkaSecret();
        kafkaSecret.setCompanyEmail("test@onibex.com");
        kafkaSecret.setSecretName("my-secret");

        when(workspaceRepository.findAllByWorkspaceId("ws-123")).thenReturn(workspace);
        when(kafkaSecretRepository.findById("secret-456")).thenReturn(Optional.of(kafkaSecret));
        doThrow(new NotAllowException("missing secret", HttpStatus.CONFLICT))
                .when(kafkaSecretService).requireSecretInCluster(kafkaSecret);

        assertThrows(NotAllowException.class, () -> service.deployKafkaConnect(request));

        verifyNoInteractions(kubeKafkaConnectService, akhqConfigService, kubernetesProvider, kafkaConnectorRepository);
        verify(repository, never()).save(any());
    }
}
