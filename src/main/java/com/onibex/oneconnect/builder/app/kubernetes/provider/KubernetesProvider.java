/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onibex.oneconnect.builder.domain.util.FileReaderUtils;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class KubernetesProvider implements iKubernetesProvider {

    private static final Logger logger = LoggerFactory.getLogger(KubernetesProvider.class);
    private static final String ERROR_SENDING_REQUEST = "ERROR sending request: ";

    @Value("${kubernetes.domain}")
    private String domain;
    @Value("${kubernetes.tokenpath}")
    private String tokenPath;
    @Value("${kubernetes.createdeploymentapi}")
    private String createdeploymentapi;

    private final FileReaderUtils fileReaderUtils;

    @Autowired
    public KubernetesProvider(FileReaderUtils fileReaderUtils) {
        this.fileReaderUtils = fileReaderUtils;
    }

    @Override
    public Boolean processManifiest(Object deploymentTemplate, String url) {
        try {
            // Deshabilitar la validación SSL porque el certificado de kubernetes no es seguro
            disableSslVerification();
            // Crear RestTemplate con configuración personalizada
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());
            HttpHeaders headers = new HttpHeaders();
            //se debe limpiar los saltos de lineas del token porque asi los guarda kubernetes cuando crea los pods y no son validos
            headers.setBearerAuth(fileReaderUtils.readFileContent(tokenPath).replaceAll("\\s", ""));
            HttpEntity<Object> body = new HttpEntity<>(deploymentTemplate, headers);
            restTemplate.postForEntity(url, body, Void.class);
            return true;
        } catch (Exception e) {
            logger.error(ERROR_SENDING_REQUEST, e);
        }
        return false;
    }

    public void deleteResource(String resourceName, String baseUrl) {
        String url = baseUrl + "/" + resourceName;
        logger.info("Requesting deletion of Kubernetes resource: '{}'", resourceName);

        try {
            disableSslVerification();
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());

            HttpHeaders headers = new HttpHeaders();
            String token = fileReaderUtils.readFileContent(tokenPath).trim();
            headers.setBearerAuth(token);

            HttpEntity<Object> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);

        } catch (HttpClientErrorException.NotFound e) {
            logger.warn("Resource '{}' not found (404). Considered already deleted. URL: {}", resourceName, url);
        } catch (HttpClientErrorException e) {
            logger.error("HTTP Client error while deleting resource '{}'. Status: {}. Response: {}",
                    resourceName, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("Failed to delete resource '" + resourceName + "' due to client error: " + e.getStatusCode(), e);
        } catch (HttpServerErrorException e) {
            logger.error("Kubernetes server error while attempting to delete resource '{}'. Status: {}. Response: {}",
                    resourceName, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("Failed to delete resource '" + resourceName + "' due to server error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            logger.error("Unexpected error while attempting to delete Kubernetes resource '{}'. URL: {}", resourceName, url, e);
            throw new RuntimeException("Unexpected error communicating with Kubernetes API to delete '" + resourceName + "'", e);
        }
    }

    public void createOrReplaceManifest(Object manifest,
                                        String baseUrl,
                                        String resourceName) {
        try {
            disableSslVerification();
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(
                    fileReaderUtils.readFileContent(tokenPath)
                            .replaceAll("\\s", ""));

            HttpEntity<Object> body = new HttpEntity<>(manifest, headers);

            try {
                // Intentar crear (POST)
                restTemplate.postForEntity(baseUrl, body, Void.class);
                logger.info("Resource '{}' created successfully", resourceName);

            } catch (HttpClientErrorException.Conflict e) {
                // Ya existe → actualizar (PUT)
                String putUrl = baseUrl + "/" + resourceName;
                restTemplate.exchange(
                        putUrl, HttpMethod.PUT, body, Void.class);
                logger.info("Resource '{}' already existed, "
                        + "updated successfully", resourceName);
            }

        } catch (HttpClientErrorException e) {
            logger.error("HTTP error creating/updating '{}'. "
                            + "Status: {}. Response: {}",
                    resourceName, e.getStatusCode(),
                    e.getResponseBodyAsString(), e);
            throw new RuntimeException(
                    "Failed to create/update resource '"
                            + resourceName + "': " + e.getStatusCode(), e);

        } catch (Exception e) {
            logger.error("Unexpected error creating/updating '{}': {}",
                    resourceName, e.getMessage(), e);
            throw new RuntimeException(
                    "Failed to create/update resource: "
                            + resourceName, e);
        }
    }



    @Override
    public Boolean putManifest(String deploymentTemplate, String url) {
        try {
            // Deshabilitar la validación SSL porque el certificado de kubernetes no es seguro
            disableSslVerification();
            // Crear RestTemplate con configuración personalizada
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());
            HttpHeaders headers = new HttpHeaders();
            //se debe limpiar los saltos de lineas del token porque asi los guarda kubernetes cuando crea los pods y no son validos
            headers.setBearerAuth(fileReaderUtils.readFileContent(tokenPath).replaceAll("\\s", ""));
            headers.setContentType(MediaType.valueOf("application/json"));
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> body = new HttpEntity<>(deploymentTemplate, headers);
            restTemplate.put(url, body, Void.class);
            return true;
        } catch (Exception e) {
            logger.error(ERROR_SENDING_REQUEST, e);
        }
        return false;
    }

    @Override
    public String readOperationApi(String url) {
        try {
            disableSslVerification();
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(fileReaderUtils.readFileContent(tokenPath).replaceAll("\\s", ""));
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return responseEntity.getBody();
        } catch (Exception e) {
            logger.error(ERROR_SENDING_REQUEST, e);
            return null;
        }
    }

    /**
     * GETs a resource to check that it exists: true on 2xx and false on 404. Any other failure
     * (403, 5xx, timeout, unreachable API) is thrown, because it does not prove that the resource
     * is missing. Unlike readOperationApi, a 404 is not logged as an error.
     */
    public boolean resourceExists(String url) {
        try {
            disableSslVerification();
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(fileReaderUtils.readFileContent(tokenPath).replaceAll("\\s", ""));
            HttpEntity<String> entity = new HttpEntity<>(headers);
            restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (Exception e) {
            throw new IllegalStateException("Could not check Kubernetes resource " + url + ": " + e.getMessage(), e);
        }
    }

    private void disableSslVerification() throws Exception {
        // Create a trust manager that does not validate certificate chains
        javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[]{
                new javax.net.ssl.X509TrustManager() {
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }
                    public void checkClientTrusted(
                            java.security.cert.X509Certificate[] certs, String authType) {
                    }
                    public void checkServerTrusted(
                            java.security.cert.X509Certificate[] certs, String authType) {
                    }
                }
        };
        // Install the all-trusting trust manager
        SSLContext sslContext = SSLContext.getInstance("SSL");
        sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
        // Set the default HostnameVerifier to always return true
        HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
            public boolean verify(String hostname, SSLSession session) {
                return true;
            }
        });
        // Set the default SSLSocketFactory to use our SSLContext
        HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
    }

    public JsonNode listResources(String baseUrl) {
        try {
            disableSslVerification();
            RestTemplate restTemplate = new RestTemplate(getRequestFactory());
            HttpHeaders headers = new HttpHeaders();
            String token = fileReaderUtils.readFileContent(tokenPath).trim();
            headers.setBearerAuth(token);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(baseUrl, HttpMethod.GET, entity, String.class);

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(response.getBody());

        } catch (HttpClientErrorException e) {
            logger.error("Client HTTP error when listing resources. Status: {}. Respuesta: {}",
                    e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("Failed to list resources because of a client error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            logger.error("Unexpected error when listing kubernetes resources. URL: {}", baseUrl, e);
            throw new RuntimeException("Unexpected error during kubernetes API communication", e);
        }
    }

    // Método para obtener la fábrica de solicitudes con configuración personalizada
    private SimpleClientHttpRequestFactory getRequestFactory() {
        return new SimpleClientHttpRequestFactory();
    }
}
