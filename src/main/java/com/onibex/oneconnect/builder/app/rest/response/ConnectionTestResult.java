/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.response;

public class ConnectionTestResult {

    private int schemaRegistryStatusCode;
    private int kafkaStatusCode;

    public ConnectionTestResult() {}

    public ConnectionTestResult(int schemaRegistryStatusCode, int kafkaStatusCode) {
        this.schemaRegistryStatusCode = schemaRegistryStatusCode;
        this.kafkaStatusCode = kafkaStatusCode;
    }

    public int getSchemaRegistryStatusCode() {
        return schemaRegistryStatusCode;
    }

    public void setSchemaRegistryStatusCode(int schemaRegistryStatusCode) {
        this.schemaRegistryStatusCode = schemaRegistryStatusCode;
    }

    public int getKafkaStatusCode() {
        return kafkaStatusCode;
    }

    public void setKafkaStatusCode(int kafkaStatusCode) {
        this.kafkaStatusCode = kafkaStatusCode;
    }

}

