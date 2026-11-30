/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.asksap.service.impl;

import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeAskSapService;
import com.onibex.oneconnect.builder.app.rest.request.AskSapKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.rest.request.AskSapRequest;
import com.onibex.oneconnect.builder.app.rest.response.CreateAskSapResponse;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSap;
import com.onibex.oneconnect.builder.domain.asksap.repository.AskSapRepository;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapKafkaConfigurationService;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AskSapServiceImplTest {

    @Mock
    private AskSapRepository askSapRepository;

    @Mock
    private KubeAskSapService kubeAskSapService;

    @Mock
    private AskSapKafkaConfigurationService askSapKafkaConfigurationService;

    @Mock
    private KafkaSecretRepository kafkaSecretRepository;

    @Mock
    private KafkaSecretService kafkaSecretService;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @InjectMocks
    private AskSapServiceImpl service;

    private AskSapRequest request;
    private KafkaSecret kafkaSecret;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "isingressactive", false);

        request = new AskSapRequest();
        request.setCompanyEmail("poc@onibex.com");
        request.setTopicPrefix("TESTASK");
        request.setSapEnvironment("DEV");
        request.setOneConnectUser("sapuser");
        request.setOneConnectPassword("password123");
        request.setKafkaSecretId("secret-1");
        request.setWorkspaceId("ws-1");
        request.setAskSapKafkaConfigurationRequest(new AskSapKafkaConfigurationRequest());

        Workspace workspace = new Workspace();
        workspace.setWorkspaceId("ws-1");
        workspace.setCompanyEmail("poc@onibex.com");

        kafkaSecret = new KafkaSecret();
        kafkaSecret.setId("secret-1");
        kafkaSecret.setCompanyEmail("poc@onibex.com");
        kafkaSecret.setSecretName("default-local-kafka");
        kafkaSecret.setDisplayName("Default Local Kafka");
        kafkaSecret.setDeploymentType("ONPREMISE");

        when(workspaceRepository.findAllByWorkspaceId("ws-1")).thenReturn(workspace);
        when(kafkaSecretRepository.findById("secret-1")).thenReturn(Optional.of(kafkaSecret));
    }

    @Test
    void create_ConnectionWithoutK8sSecret_FailsBeforeCreatingAnything() {
        doThrow(new NotAllowException("missing secret", HttpStatus.CONFLICT))
                .when(kafkaSecretService).requireSecretInCluster(kafkaSecret);

        NotAllowException exception = assertThrows(NotAllowException.class, () -> service.create(request));

        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        verify(askSapRepository, never()).save(any());
        verifyNoInteractions(askSapKafkaConfigurationService);
        verify(kubeAskSapService, never()).sendAskSapTemplates(any(), any(), any(), any(), any());
        verify(kubeAskSapService, never()).createLoadBalancer(any());
        verify(kubeAskSapService, never()).processIngress(any());
    }

    @Test
    void create_ConnectionWithK8sSecret_CreatesAskSapAsBefore() {
        when(askSapRepository.save(any(AskSap.class))).thenAnswer(invocation -> {
            AskSap saved = invocation.getArgument(0);
            saved.setAskSapId("asksap-1");
            return saved;
        });

        CreateAskSapResponse response = service.create(request);

        assertEquals("asksap-1", response.getAskSapId());
        verify(kafkaSecretService).requireSecretInCluster(kafkaSecret);
        verify(askSapKafkaConfigurationService).createAskSapKafkaConfiguration(eq("asksap-1"), any(), eq("ONPREMISE"));
        verify(kubeAskSapService).sendAskSapTemplates(eq(request), any(), eq("asksap-1"),
                eq("poc-onibex.com-default-local-kafka"), eq("ONPREMISE"));
        verify(kubeAskSapService).createLoadBalancer("asksap-1");
    }
}
