/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kafka.secret.service;

import com.onibex.oneconnect.builder.app.rest.request.WorkSpaceKafkaConfigurationRequest;
import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeKafkaSecretService;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotAllowException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KafkaSecretService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaSecretService.class);

    private final KafkaSecretRepository kafkaSecretRepository;
    private final KubeKafkaSecretService kubeKafkaSecretService;

    @Autowired
    public KafkaSecretService(KafkaSecretRepository kafkaSecretRepository,
                              KubeKafkaSecretService kubeKafkaSecretService) {
        this.kafkaSecretRepository = kafkaSecretRepository;
        this.kubeKafkaSecretService = kubeKafkaSecretService;
    }

    @Transactional
    public KafkaSecret createFromWorkspaceRequest(String companyEmail,
                                                  String secretName,
                                                  WorkSpaceKafkaConfigurationRequest kafkaConfig) {

        if (kafkaSecretRepository.existsByCompanyEmailAndSecretName(companyEmail, secretName)) {
            throw new IllegalArgumentException("Secret name '" + secretName + "' already exists for this user");
        }

        KafkaSecret kafkaSecret = new KafkaSecret();
        kafkaSecret.setCompanyEmail(companyEmail);
        kafkaSecret.setSecretName(secretName);
        kafkaSecret.setDisplayName(secretName);
        kafkaSecret.setDescription(kafkaConfig.getSecretDescription());
        kafkaSecret.setDeploymentType(kafkaConfig.getDeploymentType());

        KafkaSecret saved = kafkaSecretRepository.save(kafkaSecret);

        String k8sSecretName = saved.getK8sSecretName();
        kubeKafkaSecretService.createOrUpdateSecret(k8sSecretName, companyEmail, kafkaConfig);

        return saved;
    }

    @Transactional
    public void delete(String id) {
        KafkaSecret kafkaSecret = kafkaSecretRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("KafkaSecret not found: " + id));

        String k8sSecretName = kafkaSecret.getK8sSecretName();
        kubeKafkaSecretService.deleteSecret(k8sSecretName);
        kafkaSecretRepository.deleteById(id);
    }

    public List<KafkaSecret> getByCompanyEmail(String companyEmail) {
        return kafkaSecretRepository.findAllByCompanyEmail(companyEmail);
    }

    /**
     * Fails with 409 when the connection exists in the database but its Kubernetes Secret does not
     * (for example, rows loaded by a database init script). Call it before creating anything.
     * Fails with 503 when the Kubernetes API cannot answer, because that does not prove the Secret is missing.
     */
    public void requireSecretInCluster(KafkaSecret kafkaSecret) {
        String k8sSecretName = kafkaSecret.getK8sSecretName();
        boolean secretExists;
        try {
            secretExists = kubeKafkaSecretService.secretExists(k8sSecretName);
        } catch (RuntimeException e) {
            logger.error("Could not verify Kubernetes Secret '{}' of KafkaSecret '{}'", k8sSecretName, kafkaSecret.getId(), e);
            throw new NotAllowException(
                    "Could not verify the Kubernetes Secret '" + k8sSecretName + "' of Kafka connection '"
                            + kafkaSecret.getDisplayName() + "' because the Kubernetes API did not answer correctly. "
                            + "Try again in a few minutes.",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (!secretExists) {
            logger.warn("KafkaSecret '{}' has no Kubernetes Secret '{}'", kafkaSecret.getId(), k8sSecretName);
            throw new NotAllowException(
                    "Kafka connection '" + kafkaSecret.getDisplayName() + "' has no Kubernetes Secret '"
                            + k8sSecretName + "' in the cluster. Create a new Kafka connection instead of reusing this one.",
                    HttpStatus.CONFLICT);
        }
    }

    public KafkaSecret getById(String id) {
        return kafkaSecretRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("KafkaSecret not found: " + id));
    }
}