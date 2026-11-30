/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service.impl;

import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectDeploymentRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectorRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.service.KafkaConnectDeploymentService;
import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeWorkSpaceService;
import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.app.rest.response.CreateWorkSpaceResponse;
import com.onibex.oneconnect.builder.domain.asksap.repository.AskSapRepository;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapService;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotAllowException;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.repository.SapOtelRepository;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.service.SapOtelService;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import com.onibex.oneconnect.builder.domain.workspace.service.WorkSpaceKafkaConfigurationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkspaceServiceImplTest {

    private static final String K8S_SECRET_NAME = "poc-onibex.com-default-local-kafka";

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private KubeWorkSpaceService kubeWorkSpaceService;

    @Mock
    private WorkSpaceKafkaConfigurationService workSpaceKafkaConfigurationService;

    @Mock
    private WorkspaceAccessService workspaceAccessService;

    @Mock
    private KafkaSecretRepository kafkaSecretRepository;

    @Mock
    private KafkaSecretService kafkaSecretService;

    @Mock
    private KafkaConnectorRepository kafkaConnectorRepository;

    @Mock
    private KafkaConnectDeploymentRepository kafkaConnectDeploymentRepository;

    @Mock
    private KafkaConnectDeploymentService kafkaConnectDeploymentService;

    @Mock
    private AskSapRepository askSapRepository;

    @Mock
    private AskSapService askSapService;

    @Mock
    private SapOtelRepository sapOtelRepository;

    @Mock
    private SapOtelService sapOtelService;

    @InjectMocks
    private WorkspaceServiceImpl service;

    private WorkspaceRequest request;
    private KafkaSecret kafkaSecret;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "isingressactive", false);

        request = new WorkspaceRequest();
        request.setCompanyEmail("poc@onibex.com");
        request.setTopicPrefix("TESTWS");
        request.setSapEnvironment("DEV");
        request.setOneConnectUser("sapuser");
        request.setOneConnectPassword("password123");
        request.setWorkSpaceKafkaConfigurationRequest(new WorkSpaceKafkaConfigurationRequest());

        kafkaSecret = new KafkaSecret();
        kafkaSecret.setId("secret-1");
        kafkaSecret.setCompanyEmail("poc@onibex.com");
        kafkaSecret.setSecretName("default-local-kafka");
        kafkaSecret.setDisplayName("Default Local Kafka");
        kafkaSecret.setDeploymentType("ONPREMISE");
    }

    @Test
    void create_ReusedConnectionWithoutK8sSecret_FailsBeforeCreatingAnything() {
        request.setKafkaSecretId("secret-1");
        when(kafkaSecretRepository.findById("secret-1")).thenReturn(Optional.of(kafkaSecret));
        doThrow(new NotAllowException("missing secret", HttpStatus.CONFLICT))
                .when(kafkaSecretService).requireSecretInCluster(kafkaSecret);

        NotAllowException exception = assertThrows(NotAllowException.class, () -> service.create(request));

        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        verify(workspaceRepository, never()).save(any());
        verifyNoInteractions(workSpaceKafkaConfigurationService);
        verify(kubeWorkSpaceService, never()).sendWorkSpacesTemplates(any(), any(), any(), any());
        verify(kubeWorkSpaceService, never()).createLoadBalancer(any());
        verify(kubeWorkSpaceService, never()).processIngress(any());
    }

    @Test
    void create_ReusedConnectionWithK8sSecret_CreatesWorkspaceAsBefore() {
        request.setKafkaSecretId("secret-1");
        when(kafkaSecretRepository.findById("secret-1")).thenReturn(Optional.of(kafkaSecret));
        when(workspaceRepository.save(any(Workspace.class))).thenAnswer(invocation -> {
            Workspace saved = invocation.getArgument(0);
            saved.setWorkspaceId("ws-1");
            return saved;
        });

        CreateWorkSpaceResponse response = service.create(request);

        assertEquals("ws-1", response.getWorkspaceId());
        verify(kafkaSecretService).requireSecretInCluster(kafkaSecret);
        verify(workSpaceKafkaConfigurationService).createWorkSpaceKafkaConfiguration(eq("ws-1"), any());
        verify(kubeWorkSpaceService).sendWorkSpacesTemplates(eq(request), any(), eq("ws-1"), eq(K8S_SECRET_NAME));
        verify(kubeWorkSpaceService).createLoadBalancer("ws-1");
    }

    @Test
    void create_NewConnection_DoesNotCheckForExistingSecret() {
        request.setKafkaSecretName("my-kafka");
        when(kafkaSecretService.createFromWorkspaceRequest(eq("poc@onibex.com"), eq("my-kafka"), any()))
                .thenReturn(kafkaSecret);
        when(workspaceRepository.save(any(Workspace.class))).thenAnswer(invocation -> {
            Workspace saved = invocation.getArgument(0);
            saved.setWorkspaceId("ws-2");
            return saved;
        });

        service.create(request);

        verify(kafkaSecretService, never()).requireSecretInCluster(any());
        verify(kubeWorkSpaceService).sendWorkSpacesTemplates(eq(request), any(), eq("ws-2"), eq(K8S_SECRET_NAME));
    }
}
