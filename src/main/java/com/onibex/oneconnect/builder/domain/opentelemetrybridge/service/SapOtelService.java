/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.opentelemetrybridge.service;

import com.onibex.oneconnect.builder.app.rest.request.SapOtelRequest;
import com.onibex.oneconnect.builder.app.rest.response.SapOtelResponse;
import com.onibex.oneconnect.builder.app.kubernetes.provider.KubernetesProvider;
import com.onibex.oneconnect.builder.app.kubernetes.provider.service.KubeSapOtelBridgeService;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.exception.SapOtelNotFoundException;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.model.SapOtelBridge;
import com.onibex.oneconnect.builder.domain.opentelemetrybridge.repository.SapOtelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SapOtelService {

    private final SapOtelRepository sapOtelRepository;
    private final KubernetesProvider kubernetesProvider;
    private final KubeSapOtelBridgeService kubeSapOtelBridgeService;


    @Autowired
    public SapOtelService(SapOtelRepository sapOtelRepository,KubernetesProvider kubernetesProvider,KubeSapOtelBridgeService kubeSapOtelBridgeService) {
        this.sapOtelRepository = sapOtelRepository;
        this.kubernetesProvider = kubernetesProvider;
        this.kubeSapOtelBridgeService = kubeSapOtelBridgeService;
    }

    @Transactional
    public SapOtelResponse create(SapOtelRequest sapOtelRequest){
        SapOtelBridge sapOtelBridge = new SapOtelBridge(sapOtelRequest);
        sapOtelBridge = sapOtelRepository.save(sapOtelBridge);
        kubeSapOtelBridgeService.createDeploymentSapOtelBridge(sapOtelBridge,sapOtelRequest.getSapUser(),sapOtelRequest.getSapPassword());
        kubeSapOtelBridgeService.createLoadBalancer(sapOtelBridge);
        return new SapOtelResponse(sapOtelBridge);
    }

    @Transactional
    public Boolean delete(String id){
        if(this.sapOtelRepository.existsById(id)){
            kubeSapOtelBridgeService.deleteSapOtelBridgeResources(id);
            sapOtelRepository.deleteById(id);
            return true;
        }else{
            return false;
        }
    }

    public List<SapOtelResponse> getAllSapOtelByEmail(String email){
        List<SapOtelBridge> sapOtelBridgeList = this.sapOtelRepository.findAllByUsername(email);
        List<SapOtelResponse> sapOtelResponseList = new ArrayList<>();
        sapOtelBridgeList.forEach(sapOtelBridge ->
                sapOtelResponseList.add(new SapOtelResponse(sapOtelBridge)));
        return sapOtelResponseList;
    }



    public SapOtelResponse getSapOtelById(String id){
        Optional<SapOtelBridge> sapOtelBridge = this.sapOtelRepository.findById(id);
        if(sapOtelBridge.isPresent()){
            return new SapOtelResponse(sapOtelBridge.get());
        }else{
            throw new SapOtelNotFoundException("SapOtel not found for id " + id);
        }
    }

    public SapOtelResponse getSapOtelByWorkspaceId(String workspaceId){
        SapOtelBridge sapOtelBridge = this.sapOtelRepository.findByWorkspaceId(workspaceId);
        if(sapOtelBridge!=null){
            return new SapOtelResponse(sapOtelBridge);
        }else{
            throw new SapOtelNotFoundException("SapOtel not found for id " + workspaceId);
        }
    }

    public String getUrl(String bridgeId) {
        SapOtelBridge sapOtelBridge = sapOtelRepository.findById(bridgeId)
                .orElseThrow(() -> new SapOtelNotFoundException("SapOtel not found for id " + bridgeId));

        String loadBalancerAddress = sapOtelBridge.getLoadBalancerAddress();
        if (loadBalancerAddress == null) {
            loadBalancerAddress = kubeSapOtelBridgeService.getLoadBalancerAddress(bridgeId);
            if (loadBalancerAddress == null) {
                throw new IllegalStateException(
                        "LoadBalancer external address not yet assigned for SapOtelBridge: " + bridgeId);
            }
            sapOtelBridge.setLoadBalancerAddress(loadBalancerAddress);
            sapOtelRepository.save(sapOtelBridge);
        }
        return String.format(
                "http://%s:9124/sap-otel/api/v1/sap-events/%s",
                loadBalancerAddress,
                bridgeId
        );
    }





}
