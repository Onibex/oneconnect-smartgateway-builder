/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider.service;

import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesInfrastructureConfig;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesKafkaConnectProperties;
import com.onibex.oneconnect.builder.app.kubernetes.provider.config.KubernetesWorkSpaceProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KubeKafkaSecretServiceTest {

    private static final String SECRET_URL =
            "https://kubernetes.default.svc/api/v1/namespaces/oneconnect/secrets/poc-onibex.com-default-local-kafka";

    @Mock
    private KubernetesProvider kubernetesProvider;

    @Mock
    private KubernetesInfrastructureConfig kubeConfig;

    @Mock
    private KubernetesWorkSpaceProperties kubernetesWorkSpaceProperties;

    @Mock
    private KubernetesKafkaConnectProperties kafkaConnectProperties;

    @InjectMocks
    private KubeKafkaSecretService service;

    @BeforeEach
    void setUp() {
        when(kubeConfig.getDomain()).thenReturn("https://kubernetes.default.svc");
        when(kubernetesWorkSpaceProperties.getNamespace()).thenReturn("oneconnect");
    }

    @Test
    void secretExists_FalseWhenKubernetesAnswers404() {
        when(kubernetesProvider.resourceExists(SECRET_URL)).thenReturn(false);

        assertFalse(service.secretExists("poc-onibex.com-default-local-kafka"));
    }

    @Test
    void secretExists_TrueWhenSecretExists() {
        when(kubernetesProvider.resourceExists(SECRET_URL)).thenReturn(true);

        assertTrue(service.secretExists("poc-onibex.com-default-local-kafka"));
    }

    @Test
    void secretExists_PropagatesErrorsThatAreNot404() {
        when(kubernetesProvider.resourceExists(SECRET_URL)).thenThrow(new IllegalStateException("403 Forbidden"));

        assertThrows(IllegalStateException.class, () -> service.secretExists("poc-onibex.com-default-local-kafka"));
    }
}
