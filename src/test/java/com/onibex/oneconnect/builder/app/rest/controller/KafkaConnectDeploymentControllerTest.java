/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onibex.oneconnect.builder.app.kafka.connector.service.KafkaConnectDeploymentService;
import com.onibex.oneconnect.builder.app.rest.request.KafkaConnectDeploymentRequest;
import com.onibex.oneconnect.builder.app.rest.response.KafkaConnectDeploymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(KafkaConnectDeploymentController.class)
class KafkaConnectDeploymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KafkaConnectDeploymentService service;

    @Autowired
    private ObjectMapper objectMapper;

    private KafkaConnectDeploymentRequest request;
    private KafkaConnectDeploymentResponse response;

    @BeforeEach
    void setUp() {
        request = new KafkaConnectDeploymentRequest();
        request.setWorkspaceId("ws-123");
        request.setKafkaSecretId("secret-123");
        
        response = new KafkaConnectDeploymentResponse();
        response.setId("deploy-123");
        response.setWorkspaceId("ws-123");
        response.setStatus("ACTIVE");
    }

    @Test
    void createDeployment_ShouldReturnCreated() throws Exception {
        when(service.deployKafkaConnect(any(KafkaConnectDeploymentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/kafka-connect-deployment")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("deploy-123"))
                .andExpect(jsonPath("$.workspaceId").value("ws-123"));
    }

    @Test
    void getDeploymentStatus_ShouldReturnOk() throws Exception {
        when(service.getDeploymentByWorkspaceId("ws-123")).thenReturn(response);

        mockMvc.perform(get("/api/v1/kafka-connect-deployment/ws-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("deploy-123"));
    }

    @Test
    void deleteDeployment_ShouldReturnNoContent() throws Exception {
        doNothing().when(service).deleteDeployment("deploy-123");

        mockMvc.perform(delete("/api/v1/kafka-connect-deployment/deploy-123"))
                .andExpect(status().isNoContent());
    }
}
