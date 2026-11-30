/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.connector.service;

import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnectDeployment;
import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnector;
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
import com.onibex.oneconnect.builder.app.rest.response.KafkaConnectDeploymentResponse;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaConnectDeploymentServiceTest {

    @Mock
    private KafkaConnectDeploymentRepository repository;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private KafkaSecretRepository kafkaSecretRepository;

    @Mock
    private KafkaSecretService kafkaSecretService;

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

    @Mock
    private KafkaConnectorRepository kafkaConnectorRepository;

    @InjectMocks
    private KafkaConnectDeploymentService service;

    private KafkaConnectDeploymentRequest request;
    private Workspace workspace;
    private KafkaSecret kafkaSecret;
    private KafkaConnectDeployment deployment;

    @BeforeEach
    void setUp() {
        request = new KafkaConnectDeploymentRequest();
        request.setWorkspaceId("ws-123");
        request.setKafkaSecretId("secret-456");

        workspace = new Workspace();
        workspace.setCompanyEmail("test@onibex.com");
        // assume it has getters

        kafkaSecret = new KafkaSecret();
        kafkaSecret.setCompanyEmail("test@onibex.com");
        kafkaSecret.setSecretName("my-secret");

        when(kafkaConnectProperties.getNamespace()).thenReturn("kafka");
        when(kubernetesWorkSpaceProperties.getNamespace()).thenReturn("oneconnect");

        // Mock K8s secret read: return a Base64-encoded PLAINTEXT (NO_SECURITY) protocol
        // so readAndTranslateSecurityProtocol doesn't need a real K8s cluster
        String fakeSecretJson = "{\"data\":{\"KAFKAPROPERTIES_SECURITYPROTOCOL\":\"" +
                java.util.Base64.getEncoder().encodeToString("NO_SECURITY".getBytes()) + "\"}}";
        when(kubernetesProvider.readOperationApi(any())).thenReturn(fakeSecretJson);

        deployment = new KafkaConnectDeployment();
        deployment.setId("deploy-789");
        deployment.setWorkspaceId("ws-123");
        deployment.setCreatedAt(LocalDateTime.now());
        deployment.setStatus("ACTIVE");
    }

    @Test
    void deployKafkaConnect_Success_NewDeployment() {
        when(workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(workspace);
        when(kafkaSecretRepository.findById(request.getKafkaSecretId())).thenReturn(Optional.of(kafkaSecret));
        when(kafkaConnectorRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(Collections.emptyList());
        when(repository.findByWorkspaceId(request.getWorkspaceId())).thenReturn(Optional.empty());
        when(repository.save(any(KafkaConnectDeployment.class))).thenReturn(deployment);

        KafkaConnectDeploymentResponse response = service.deployKafkaConnect(request);

        assertNotNull(response);
        verify(kafkaConnectorRepository).findAllByWorkspaceId(request.getWorkspaceId());
        verify(kafkaConnectorRepository, never()).deleteAll(any());
        verify(kubeKafkaConnectService).sendKafkaConnectTemplates(
                eq(request), eq(kafkaSecret.getK8sSecretName()), eq(workspace.getCompanyEmail()),
                eq("PLAINTEXT"), eq(""));
        verify(akhqConfigService).registerConnectInAkhq(request.getWorkspaceId(), "http://connect-" + request.getWorkspaceId() + ".kafka.svc.cluster.local:8083");
        verify(repository).save(any(KafkaConnectDeployment.class));
    }

    @Test
    void deployKafkaConnect_Success_IdempotentUpdate() {
        when(workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(workspace);
        when(kafkaSecretRepository.findById(request.getKafkaSecretId())).thenReturn(Optional.of(kafkaSecret));
        when(kafkaConnectorRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(Collections.emptyList());
        when(repository.findByWorkspaceId(request.getWorkspaceId())).thenReturn(Optional.of(deployment));
        when(repository.save(any(KafkaConnectDeployment.class))).thenReturn(deployment);

        KafkaConnectDeploymentResponse response = service.deployKafkaConnect(request);

        assertNotNull(response);
        verify(kafkaConnectorRepository).findAllByWorkspaceId(request.getWorkspaceId());
        verify(kafkaConnectorRepository, never()).deleteAll(any());
        verify(kubeKafkaConnectService).sendKafkaConnectTemplates(
                eq(request), eq(kafkaSecret.getK8sSecretName()), eq(workspace.getCompanyEmail()),
                eq("PLAINTEXT"), eq(""));
        verify(akhqConfigService).registerConnectInAkhq(request.getWorkspaceId(), "http://connect-" + request.getWorkspaceId() + ".kafka.svc.cluster.local:8083");
        verify(repository).save(deployment);
    }

    @Test
    void deployKafkaConnect_Success_CleansOrphanConnectors() {
        when(workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(workspace);
        when(kafkaSecretRepository.findById(request.getKafkaSecretId())).thenReturn(Optional.of(kafkaSecret));

        KafkaConnector orphanConnector = new KafkaConnector();
        orphanConnector.setId("orphan-1");
        orphanConnector.setWorkspaceId("ws-123");
        orphanConnector.setConnectorName("old-connector");

        when(kafkaConnectorRepository.findAllByWorkspaceId(request.getWorkspaceId()))
                .thenReturn(java.util.List.of(orphanConnector));
        when(repository.findByWorkspaceId(request.getWorkspaceId())).thenReturn(Optional.empty());
        when(repository.save(any(KafkaConnectDeployment.class))).thenReturn(deployment);

        KafkaConnectDeploymentResponse response = service.deployKafkaConnect(request);

        assertNotNull(response);
        verify(kafkaConnectorRepository).findAllByWorkspaceId(request.getWorkspaceId());
        verify(kafkaConnectorRepository).deleteAll(java.util.List.of(orphanConnector));
        verify(repository).save(any(KafkaConnectDeployment.class));
    }

    @Test
    void deployKafkaConnect_ThrowsWorkspaceNotFound() {
        when(workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(null);

        assertThrows(EntityNotFoundException.class, () -> service.deployKafkaConnect(request));
        verifyNoInteractions(kubeKafkaConnectService);
    }

    @Test
    void deployKafkaConnect_ThrowsSecretMismatch() {
        kafkaSecret.setCompanyEmail("different@onibex.com");
        when(workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId())).thenReturn(workspace);
        when(kafkaSecretRepository.findById(request.getKafkaSecretId())).thenReturn(Optional.of(kafkaSecret));

        assertThrows(IllegalArgumentException.class, () -> service.deployKafkaConnect(request));
        verifyNoInteractions(kubeKafkaConnectService);
    }

    @Test
    void getDeploymentByWorkspaceId_Success() {
        when(repository.findByWorkspaceId("ws-123")).thenReturn(Optional.of(deployment));

        KafkaConnectDeploymentResponse response = service.getDeploymentByWorkspaceId("ws-123");
        assertNotNull(response);
        assertEquals("ws-123", response.getWorkspaceId());
    }

    @Test
    void deleteDeployment_Success_WithConnectors() {
        when(repository.findById("deploy-789")).thenReturn(Optional.of(deployment));

        KafkaConnector connector1 = new KafkaConnector();
        connector1.setId("conn-1");
        connector1.setWorkspaceId("ws-123");
        connector1.setConnectorName("connector-one");

        KafkaConnector connector2 = new KafkaConnector();
        connector2.setId("conn-2");
        connector2.setWorkspaceId("ws-123");
        connector2.setConnectorName("connector-two");

        when(kafkaConnectorRepository.findAllByWorkspaceId("ws-123"))
                .thenReturn(java.util.List.of(connector1, connector2));

        service.deleteDeployment("deploy-789");

        verify(kafkaConnectorRepository).findAllByWorkspaceId("ws-123");
        verify(kafkaConnectorRepository).deleteAll(java.util.List.of(connector1, connector2));
        verify(kubeKafkaConnectService).deleteKafkaConnectResources("ws-123");
        verify(akhqConfigService).removeConnectFromAkhq("ws-123");
        verify(repository).deleteById("deploy-789");
    }

    @Test
    void deleteDeployment_Success_WithoutConnectors() {
        when(repository.findById("deploy-789")).thenReturn(Optional.of(deployment));

        when(kafkaConnectorRepository.findAllByWorkspaceId("ws-123"))
                .thenReturn(Collections.emptyList());

        service.deleteDeployment("deploy-789");

        verify(kafkaConnectorRepository).findAllByWorkspaceId("ws-123");
        verify(kafkaConnectorRepository, never()).deleteAll(any());
        verify(kubeKafkaConnectService).deleteKafkaConnectResources("ws-123");
        verify(akhqConfigService).removeConnectFromAkhq("ws-123");
        verify(repository).deleteById("deploy-789");
    }

    @Test
    void deleteDeployment_ThrowsNotFound() {
        when(repository.findById("non-existent")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.deleteDeployment("non-existent"));

        verifyNoInteractions(kafkaConnectorRepository, kubeKafkaConnectService, akhqConfigService);
        verify(repository, never()).deleteById(any());
    }
}
