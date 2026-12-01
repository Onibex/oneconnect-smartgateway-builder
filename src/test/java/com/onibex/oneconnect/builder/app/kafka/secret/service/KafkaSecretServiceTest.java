/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.secret.service;

import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeKafkaSecretService;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotAllowException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaSecretServiceTest {

    private static final String K8S_SECRET_NAME = "poc-onibex.com-default-local-kafka";

    @Mock
    private KafkaSecretRepository kafkaSecretRepository;

    @Mock
    private KubeKafkaSecretService kubeKafkaSecretService;

    @InjectMocks
    private KafkaSecretService service;

    private KafkaSecret kafkaSecret;

    @BeforeEach
    void setUp() {
        kafkaSecret = new KafkaSecret();
        kafkaSecret.setId("secret-1");
        kafkaSecret.setCompanyEmail("poc@onibex.com");
        kafkaSecret.setSecretName("default-local-kafka");
        kafkaSecret.setDisplayName("Default Local Kafka");
    }

    @Test
    void requireSecretInCluster_Throws409WhenSecretIsMissing() {
        when(kubeKafkaSecretService.secretExists(K8S_SECRET_NAME)).thenReturn(false);

        NotAllowException exception = assertThrows(NotAllowException.class,
                () -> service.requireSecretInCluster(kafkaSecret));

        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        assertTrue(exception.getMessage().contains("Default Local Kafka"));
        assertTrue(exception.getMessage().contains(K8S_SECRET_NAME));
        verifyNoInteractions(kafkaSecretRepository);
    }

    @Test
    void requireSecretInCluster_PassesWhenSecretExists() {
        when(kubeKafkaSecretService.secretExists(K8S_SECRET_NAME)).thenReturn(true);

        assertDoesNotThrow(() -> service.requireSecretInCluster(kafkaSecret));
    }

    @Test
    void requireSecretInCluster_Throws503WhenKubernetesCannotBeChecked() {
        when(kubeKafkaSecretService.secretExists(K8S_SECRET_NAME))
                .thenThrow(new IllegalStateException("403 Forbidden"));

        NotAllowException exception = assertThrows(NotAllowException.class,
                () -> service.requireSecretInCluster(kafkaSecret));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getHttpStatus());
        assertTrue(exception.getMessage().contains("Default Local Kafka"));
        assertTrue(exception.getMessage().contains(K8S_SECRET_NAME));
        verifyNoInteractions(kafkaSecretRepository);
    }
}
