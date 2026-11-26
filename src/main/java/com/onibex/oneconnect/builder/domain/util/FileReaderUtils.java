/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.util;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Component
public class FileReaderUtils {

    private final ResourceLoader resourceLoader;


    public FileReaderUtils(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public String readFileContent(String path) throws IOException {
        String filePath = "file:"+path;

        Resource resource = resourceLoader.getResource(filePath);

        if (!resource.exists()) {
            throw new IOException("The file does not exists: " + filePath);
        }

        // Usar un InputStreamReader y BufferedReader para leer el contenido del archivo
        try (InputStreamReader inputStreamReader = new InputStreamReader(resource.getInputStream());
             BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {

            // Leer el contenido del archivo línea por línea
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                content.append(line).append("\n");
            }

            return content.toString();
        }
    }
}
