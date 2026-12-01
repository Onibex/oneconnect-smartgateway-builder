/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.workspace.service.impl;

import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.app.rest.response.CreateWorkSpaceResponse;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpaceKafkaConfigurationData;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpacesData;
import com.onibex.oneconnect.builder.app.kafka.secret.model.KafkaSecret;
import com.onibex.oneconnect.builder.app.kafka.secret.repository.KafkaSecretRepository;
import com.onibex.oneconnect.builder.app.kafka.secret.service.KafkaSecretService;
import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnectDeployment;
import com.onibex.oneconnect.builder.app.kafka.connector.model.KafkaConnector;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectDeploymentRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.repository.KafkaConnectorRepository;
import com.onibex.oneconnect.builder.app.kafka.connector.service.KafkaConnectDeploymentService;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeWorkSpaceService;
import com.onibex.oneconnect.builder.domain.asksap.model.AskSap;
import com.onibex.oneconnect.builder.domain.asksap.repository.AskSapRepository;
import com.onibex.oneconnect.builder.domain.asksap.service.AskSapService;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.model.SapOtelBridge;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.repository.SapOtelRepository;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.service.SapOtelService;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkSpaceKafkaConfiguration;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkspaceAccess;
import com.onibex.oneconnect.builder.domain.workspace.repository.WorkspaceRepository;
import com.onibex.oneconnect.builder.domain.workspace.service.WorkSpaceKafkaConfigurationService;
import com.onibex.oneconnect.builder.domain.workspace.service.WorkspaceService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkspaceServiceImpl implements WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final KubeWorkSpaceService kubeWorkSpaceService;
    private final WorkSpaceKafkaConfigurationService workSpaceKafkaConfigurationService;
    private final WorkspaceAccessService workspaceAccessService;
    private final KafkaSecretRepository kafkaSecretRepository;
    private final KafkaSecretService kafkaSecretService;
    private final KafkaConnectorRepository kafkaConnectorRepository;
    private final KafkaConnectDeploymentRepository kafkaConnectDeploymentRepository;
    private final KafkaConnectDeploymentService kafkaConnectDeploymentService;
    private final AskSapRepository askSapRepository;
    private final AskSapService askSapService;
    private final SapOtelRepository sapOtelRepository;
    private final SapOtelService sapOtelService;

    private static final Logger logger = LoggerFactory.getLogger(WorkspaceServiceImpl.class);

    @Value("${kubernetes.oneconnectdomain}")
    private String oneconnectdomain;

    @Value("${kubernetes.isingressactive}")
    private Boolean isingressactive;

    @Autowired
    public WorkspaceServiceImpl(WorkspaceRepository workspaceRepository,
                                KubeWorkSpaceService kubernetesService,
                                WorkSpaceKafkaConfigurationService workSpaceKafkaConfigurationService,
                                WorkspaceAccessService workspaceAccessService,
                                KafkaSecretRepository kafkaSecretRepository,
                                KafkaSecretService kafkaSecretService,
                                KafkaConnectorRepository kafkaConnectorRepository,
                                KafkaConnectDeploymentRepository kafkaConnectDeploymentRepository,
                                KafkaConnectDeploymentService kafkaConnectDeploymentService,
                                AskSapRepository askSapRepository,
                                AskSapService askSapService,
                                SapOtelRepository sapOtelRepository,
                                SapOtelService sapOtelService) {
        this.workspaceRepository = workspaceRepository;
        this.kubeWorkSpaceService = kubernetesService;
        this.workSpaceKafkaConfigurationService = workSpaceKafkaConfigurationService;
        this.workspaceAccessService = workspaceAccessService;
        this.kafkaSecretRepository = kafkaSecretRepository;
        this.kafkaSecretService = kafkaSecretService;
        this.kafkaConnectorRepository = kafkaConnectorRepository;
        this.kafkaConnectDeploymentRepository = kafkaConnectDeploymentRepository;
        this.kafkaConnectDeploymentService = kafkaConnectDeploymentService;
        this.askSapRepository = askSapRepository;
        this.askSapService = askSapService;
        this.sapOtelRepository = sapOtelRepository;
        this.sapOtelService = sapOtelService;
    }

    @Override
    @Transactional
    public CreateWorkSpaceResponse create(WorkspaceRequest workspaceRequest) {
        kubeWorkSpaceService.checkWorkspaceLimit();

        String companyEmail = workspaceRequest.getCompanyEmail();
        KafkaSecret kafkaSecret;
        String k8sSecretName;

        if (workspaceRequest.getKafkaSecretId() != null) {
            logger.info("Reusing existing secret with ID: {}", workspaceRequest.getKafkaSecretId());

            kafkaSecret = kafkaSecretRepository.findById(workspaceRequest.getKafkaSecretId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "KafkaSecret not found: " + workspaceRequest.getKafkaSecretId()));

            if (!kafkaSecret.getCompanyEmail().equals(companyEmail)) {
                throw new IllegalArgumentException("KafkaSecret does not belong to this user");
            }

            kafkaSecretService.requireSecretInCluster(kafkaSecret);

            k8sSecretName = kafkaSecret.getK8sSecretName();
            workspaceRequest.getWorkSpaceKafkaConfigurationRequest()
                    .setDeploymentType(kafkaSecret.getDeploymentType());

            logger.info("Secret found: {} (K8s: {})", kafkaSecret.getId(), k8sSecretName);

        } else {
            logger.info("Creating new secret for user: {}", companyEmail);

            String secretName = workspaceRequest.getKafkaSecretName() != null
                    ? workspaceRequest.getKafkaSecretName()
                    : "default-kafka";

            kafkaSecret = kafkaSecretService.createFromWorkspaceRequest(
                    companyEmail,
                    secretName,
                    workspaceRequest.getWorkSpaceKafkaConfigurationRequest()
            );

            k8sSecretName = kafkaSecret.getK8sSecretName();

            logger.info("New secret created: {} (K8s: {})", kafkaSecret.getId(), k8sSecretName);
        }

        Workspace workspace = new Workspace(workspaceRequest);
        workspace.setKafkaSecretId(kafkaSecret.getId());
        workspace = workspaceRepository.save(workspace);

        logger.info("Workspace saved with ID: {}, referencing kafkaSecretId: {}",
                workspace.getWorkspaceId(), kafkaSecret.getId());

        WorkSpaceKafkaConfiguration workSpaceKafkaConfiguration =
                workSpaceKafkaConfigurationService.createWorkSpaceKafkaConfiguration(
                        workspace.getWorkspaceId(),
                        workspaceRequest.getWorkSpaceKafkaConfigurationRequest());

        kubeWorkSpaceService.sendWorkSpacesTemplates(
                workspaceRequest,
                workspaceRequest.getWorkSpaceKafkaConfigurationRequest(),
                workspace.getWorkspaceId(),
                k8sSecretName);

        if (this.isingressactive == true) {
            kubeWorkSpaceService.processIngress(workspace.getWorkspaceId());
        } else {
            kubeWorkSpaceService.createLoadBalancer(workspace.getWorkspaceId());
        }

        CreateWorkSpaceResponse response = new CreateWorkSpaceResponse(workspace);
        return response;
    }

    @Override
    @Transactional
    public void delete(String workspaceId) {
        logger.info("Starting full deletion process for workspaceId: {}", workspaceId);

        Workspace workspace = workspaceRepository.findAllByWorkspaceId(workspaceId);
        if (workspace == null) {
            throw new EntityNotFoundException("Workspace with ID " + workspaceId + " not found.");
        }

        String companyEmail = workspace.getCompanyEmail();
        String kafkaSecretId = workspace.getKafkaSecretId();

        // 1. Delete associated Kafka Connect Deployment (and K8s Connect resources, AKHQ connection) if it exists
        kafkaConnectDeploymentRepository.findByWorkspaceId(workspaceId).ifPresent(deployment -> {
            logger.info("Cascade Deletion: Deleting Kafka Connect Deployment '{}' for workspace '{}'", deployment.getId(), workspaceId);
            kafkaConnectDeploymentService.deleteDeployment(deployment.getId());
        });

        // 2. Delete all connector records for this workspace in the database
        List<KafkaConnector> connectors = kafkaConnectorRepository.findAllByWorkspaceId(workspaceId);
        if (!connectors.isEmpty()) {
            logger.info("Cascade Deletion: Deleting {} database connector records for workspace '{}'", connectors.size(), workspaceId);
            kafkaConnectorRepository.deleteAll(connectors);
        }

        // 3. Delete associated AskSap (and its K8s resources) if it exists
        AskSap relatedAskSap = askSapRepository.findByWorkspaceId(workspaceId);
        if (relatedAskSap != null) {
            logger.info("Cascade Deletion: Deleting AskSap '{}' for workspace '{}'", relatedAskSap.getAskSapId(), workspaceId);
            askSapService.delete(relatedAskSap.getAskSapId());
        }

        // 4. Delete associated SapOtelBridge (and its K8s resources) if it exists
        SapOtelBridge relatedSapOtelBridge = sapOtelRepository.findByWorkspaceId(workspaceId);
        if (relatedSapOtelBridge != null) {
            logger.info("Cascade Deletion: Deleting SapOtelBridge '{}' for workspace '{}'", relatedSapOtelBridge.getId(), workspaceId);
            sapOtelService.delete(relatedSapOtelBridge.getId());
        }

        // 5. Delete other Kubernetes and DB resources
        kubeWorkSpaceService.deleteWorkspaceResources(workspaceId);

        logger.info("Kubernetes resources deleted. Proceeding to remove database records.");
        workSpaceKafkaConfigurationService.deleteConfigurationByWorkspaceId(workspaceId);
        workspaceRepository.deleteById(workspaceId);

        List<Workspace> remainingWorkspacesWithSameSecret = workspaceRepository
                .findAllByKafkaSecretId(kafkaSecretId);

        if (remainingWorkspacesWithSameSecret.isEmpty()) {
            logger.info("No workspaces remaining for secret '{}'. Deleting secret.", kafkaSecretId);
            kafkaSecretService.delete(kafkaSecretId);
        } else {
            logger.info("Secret '{}' is still used by {} workspace(s). Keeping it.",
                    kafkaSecretId, remainingWorkspacesWithSameSecret.size());
        }

        logger.info("Workspace '{}' and all its associated resources have been successfully deleted.", workspaceId);
    }

    @Override
    public List<Workspace> getWorkspacesByCompanyEmail(String companyEmail) {
        List<Workspace> workspaces = workspaceRepository.findAllByCompanyEmail(companyEmail);
        List<WorkspaceAccess> workspaceAccesses = workspaceAccessService.findAllByEmail(companyEmail);
        for (WorkspaceAccess workspaceAccess : workspaceAccesses) {
            Workspace workspaceWithAcccess = getWorkspace(workspaceAccess.getWorkspaceId());
            workspaces.add(workspaceWithAcccess);
        }
        return workspaces;
    }

    @Override
    public Workspace getWorkspace(String workspaceId) {
        Workspace workspace = this.workspaceRepository.findAllByWorkspaceId(workspaceId);
        return workspace;
    }

    @Override
    public List<WorkSpacesData> getWorkspacesRequest(String companyEmail) {
        List<Workspace> workspaces = getWorkspacesByCompanyEmail(companyEmail);
        List<WorkSpacesData> workSpacesData = new ArrayList<WorkSpacesData>();
        for (Workspace workspace : workspaces) {
            workSpacesData.add(processWorkSpaceAndKafkaConfiguration(workspace));
        }
        return workSpacesData;
    }

    @Override
    public WorkSpacesData getWorkspaceRequest(String workspaceId) {
        Workspace workspace = getWorkspace(workspaceId);
        return processWorkSpaceAndKafkaConfiguration(workspace);
    }

    private WorkSpacesData processWorkSpaceAndKafkaConfiguration(Workspace workspace) {
        WorkSpaceKafkaConfigurationData workSpaceKafkaConfigurationData =
                workSpaceKafkaConfigurationService.getConfigurationByWorkSpaceId(workspace.getWorkspaceId());

        String kafkaSecretName = null;
        if (workspace.getKafkaSecretId() != null) {
            kafkaSecretName = kafkaSecretRepository.findById(workspace.getKafkaSecretId())
                    .map(secret -> secret.getSecretName())
                    .orElse(null);
        }

        WorkSpacesData workSpacesData = new WorkSpacesData(
                workspace,
                workSpaceKafkaConfigurationData,
                kafkaSecretName
        );
        return workSpacesData;
    }

    @Override
    public String getUrl(String workspaceId) {
        if (Boolean.TRUE.equals(this.isingressactive)) {
            return String.format("https://%s/api/v1/saplistener/%s/synchronous", oneconnectdomain, workspaceId);
        }

        Workspace workspace = workspaceRepository.findAllByWorkspaceId(workspaceId);
        if (workspace == null) {
            throw new EntityNotFoundException("Workspace with ID " + workspaceId + " not found.");
        }

        String loadBalancerAddress = workspace.getLoadBalancerAddress();
        if (loadBalancerAddress == null) {
            loadBalancerAddress = kubeWorkSpaceService.getLoadBalancerAddress(workspaceId);
            if (loadBalancerAddress == null) {
                throw new IllegalStateException(
                        "LoadBalancer external address not yet assigned for workspace: " + workspaceId);
            }
            workspace.setLoadBalancerAddress(loadBalancerAddress);
            workspaceRepository.save(workspace);
        }
        return String.format("http://%s:8080/api/v1/saplistener/%s/synchronous", loadBalancerAddress, workspaceId);
    }
}