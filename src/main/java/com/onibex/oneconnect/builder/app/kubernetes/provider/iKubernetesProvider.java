/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.kubernetes.provider;

import java.io.IOException;

public interface iKubernetesProvider {

    Boolean processManifiest(Object deploymentTemplate, String url) throws IOException;
    Object readOperationApi(String url);
    Boolean putManifest(String deploymentTemplate, String url);
    void deleteResource(String resourceName, String baseUrl);
}
