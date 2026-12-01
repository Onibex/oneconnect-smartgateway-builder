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
import com.onibex.oneconnect.builder.app.rest.request.AskSapRequest;
import com.onibex.oneconnect.builder.app.rest.response.CreateAskSapResponse;
import com.onibex.oneconnect.builder.app.rest.response.AskSapData;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSap;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSapKafkaConfiguration;
import com.onibex.oneconnect.builder.domain.asksap.repository.AskSapRepository;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapKafkaConfigurationService;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapService;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AskSapServiceImpl implements AskSapService {

    private static final Logger logger = LoggerFactory.getLogger(AskSapServiceImpl.class);

    private final AskSapRepository askSapRepository;
    private final KubeAskSapService kubeAskSapService;
    private final AskSapKafkaConfigurationService askSapKafkaConfigurationService;
    private final KafkaSecretRepository kafkaSecretRepository;
    private final KafkaSecretService kafkaSecretService;
    private final WorkspaceRepository workspaceRepository;

    @Value("${kubernetes.isingressactive}")
    private Boolean isingressactive;

    @Value("${kubernetes.oneconnectdomain}")
    private String oneconnectdomain;

    @Autowired
    public AskSapServiceImpl(AskSapRepository askSapRepository,
                             KubeAskSapService kubeAskSapService,
                             AskSapKafkaConfigurationService askSapKafkaConfigurationService,
                             KafkaSecretRepository kafkaSecretRepository,
                             KafkaSecretService kafkaSecretService,
                             WorkspaceRepository workspaceRepository) {
        this.askSapRepository = askSapRepository;
        this.kubeAskSapService = kubeAskSapService;
        this.askSapKafkaConfigurationService = askSapKafkaConfigurationService;
        this.kafkaSecretRepository = kafkaSecretRepository;
        this.kafkaSecretService = kafkaSecretService;
        this.workspaceRepository = workspaceRepository;
    }

    @Override
    @Transactional
    public CreateAskSapResponse create(AskSapRequest request) {
        kubeAskSapService.checkAskSapLimit();

        String companyEmail = request.getCompanyEmail();

        Workspace workspace = workspaceRepository.findAllByWorkspaceId(request.getWorkspaceId());
        if (workspace == null) {
            throw new EntityNotFoundException("Workspace not found: " + request.getWorkspaceId());
        }
        if (!workspace.getCompanyEmail().equals(companyEmail)) {
            throw new IllegalArgumentException("Workspace does not belong to this user");
        }
        logger.info("Linking AskSap to workspaceId: {}", workspace.getWorkspaceId());

        KafkaSecret kafkaSecret = kafkaSecretRepository.findById(request.getKafkaSecretId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "KafkaSecret not found: " + request.getKafkaSecretId()));

        if (!kafkaSecret.getCompanyEmail().equals(companyEmail)) {
            throw new IllegalArgumentException("KafkaSecret does not belong to this user");
        }

        kafkaSecretService.requireSecretInCluster(kafkaSecret);

        String k8sSecretName = kafkaSecret.getK8sSecretName();
        logger.info("Using existing secret: {} (K8s: {})", kafkaSecret.getId(), k8sSecretName);

        AskSap askSap = new AskSap(request);
        askSap.setKafkaSecretId(kafkaSecret.getId());
        askSap.setWorkspaceId(workspace.getWorkspaceId());
        askSap = askSapRepository.save(askSap);

        logger.info("AskSap saved with ID: {}, referencing kafkaSecretId: {}",
                askSap.getAskSapId(), kafkaSecret.getId());

        askSapKafkaConfigurationService.createAskSapKafkaConfiguration(
                askSap.getAskSapId(),
                request.getAskSapKafkaConfigurationRequest(),
                kafkaSecret.getDeploymentType());

        kubeAskSapService.sendAskSapTemplates(
                request,
                request.getAskSapKafkaConfigurationRequest(),
                askSap.getAskSapId(),
                k8sSecretName,
                kafkaSecret.getDeploymentType());

        if (Boolean.TRUE.equals(this.isingressactive)) {
            kubeAskSapService.processIngress(askSap.getAskSapId());
        } else {
            kubeAskSapService.createLoadBalancer(askSap.getAskSapId());
        }

        return new CreateAskSapResponse(askSap);
    }

    @Override
    @Transactional
    public void delete(String askSapId) {
        logger.info("Starting full deletion process for askSapId: {}", askSapId);

        AskSap askSap = askSapRepository.findByAskSapId(askSapId);
        if (askSap == null) {
            throw new EntityNotFoundException("AskSap with ID " + askSapId + " not found.");
        }

        kubeAskSapService.deleteAskSapResources(askSapId);

        logger.info("Kubernetes resources deleted. Proceeding to remove database records.");
        askSapKafkaConfigurationService.deleteConfigurationByAskSapId(askSapId);
        askSapRepository.deleteById(askSapId);

        logger.info("AskSap '{}' and all its associated resources have been successfully deleted.", askSapId);
    }

    @Override
    public String getUrl(String askSapId) {
        if (Boolean.TRUE.equals(this.isingressactive)) {
            return String.format("https://%s/api/v1/ask-sap/%s/synchronous", oneconnectdomain, askSapId);
        }

        AskSap askSap = askSapRepository.findByAskSapId(askSapId);
        if (askSap == null) {
            throw new EntityNotFoundException("AskSap with ID " + askSapId + " not found.");
        }

        String loadBalancerAddress = askSap.getLoadBalancerAddress();
        if (loadBalancerAddress == null) {
            loadBalancerAddress = kubeAskSapService.getLoadBalancerAddress(askSapId);
            if (loadBalancerAddress == null) {
                throw new IllegalStateException(
                        "LoadBalancer external address not yet assigned for AskSap: " + askSapId);
            }
            askSap.setLoadBalancerAddress(loadBalancerAddress);
            askSapRepository.save(askSap);
        }
        return String.format("http://%s:8080/api/v1/ask-sap/%s/synchronous", loadBalancerAddress, askSapId);
    }

    @Override
    public AskSapData getByWorkspaceId(String workspaceId) {
        AskSap askSap = askSapRepository.findByWorkspaceId(workspaceId);
        if (askSap == null) {
            throw new EntityNotFoundException("AskSap not found for workspaceId: " + workspaceId);
        }
        AskSapKafkaConfiguration kafkaConfig =
                askSapKafkaConfigurationService.getConfigurationByAskSapId(askSap.getAskSapId());
        return new AskSapData(askSap, kafkaConfig);
    }
}
