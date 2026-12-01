/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider;

import com.onibex.oneconnect.builder.domain.util.FileReaderUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * resourceExists against a local HTTP server that answers like the Kubernetes API.
 */
class KubernetesProviderResourceExistsTest {

    private final AtomicReference<String> authorization = new AtomicReference<>();
    private HttpServer server;
    private String baseUrl;
    private KubernetesProvider provider;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/found", exchange -> respond(exchange, 200, "{\"kind\":\"Secret\"}"));
        server.createContext("/missing", exchange -> respond(exchange, 404, "{\"reason\":\"NotFound\"}"));
        server.createContext("/forbidden", exchange -> respond(exchange, 403, "{\"reason\":\"Forbidden\"}"));
        server.createContext("/broken", exchange -> respond(exchange, 500, "{\"reason\":\"InternalError\"}"));
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();

        FileReaderUtils fileReaderUtils = mock(FileReaderUtils.class);
        when(fileReaderUtils.readFileContent("/token")).thenReturn("test-token\n");
        provider = new KubernetesProvider(fileReaderUtils);
        ReflectionTestUtils.setField(provider, "tokenPath", "/token");
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void resourceExists_TrueOn200() {
        assertTrue(provider.resourceExists(baseUrl + "/found"));
        assertEquals("Bearer test-token", authorization.get());
    }

    @Test
    void resourceExists_FalseOn404() {
        assertFalse(provider.resourceExists(baseUrl + "/missing"));
    }

    @Test
    void resourceExists_ThrowsOn403() {
        assertThrows(IllegalStateException.class, () -> provider.resourceExists(baseUrl + "/forbidden"));
    }

    @Test
    void resourceExists_ThrowsOn500() {
        assertThrows(IllegalStateException.class, () -> provider.resourceExists(baseUrl + "/broken"));
    }

    @Test
    void resourceExists_ThrowsWhenTheApiIsUnreachable() {
        server.stop(0);
        server = null;

        assertThrows(IllegalStateException.class, () -> provider.resourceExists(baseUrl + "/found"));
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
