/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.app.rest.controller;

import com.onibex.oneconnect.builder.app.rest.request.WorkspaceAccessRequest;
import com.onibex.oneconnect.builder.app.rest.request.WorkspaceRequest;
import com.onibex.oneconnect.builder.app.rest.response.CreateWorkSpaceResponse;
import com.onibex.oneconnect.builder.app.rest.response.WorkSpacesData;
import com.onibex.oneconnect.builder.domain.workspace.dto.WorkspaceInfoDto;
import com.onibex.oneconnect.builder.domain.workspace.model.Workspace;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkspaceAccess;
import com.onibex.oneconnect.builder.domain.workspace.service.ObtainEmailService;
import com.onibex.oneconnect.builder.domain.workspace.service.WorkspaceService;
import com.onibex.oneconnect.builder.domain.workspace.service.impl.WorkspaceAccessService;
import jakarta.validation.Valid;
import org.hibernate.sql.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workspace")
public class WorkspaceController {

    private ObtainEmailService obtainEmailService;
    private final WorkspaceService workspaceService;
    private final WorkspaceAccessService workspaceAccessService;

    public WorkspaceController(WorkspaceService workspaceService, ObtainEmailService obtainEmailService, WorkspaceAccessService workspaceAccessService) {
        this.workspaceService = workspaceService;
        this.obtainEmailService = obtainEmailService;
        this.workspaceAccessService = workspaceAccessService;
    }

    @PostMapping
    public ResponseEntity<CreateWorkSpaceResponse> createWorkspace(@Valid @RequestBody WorkspaceRequest workspaceRequest) {
        return new ResponseEntity<CreateWorkSpaceResponse>(workspaceService.create(workspaceRequest), HttpStatus.CREATED);
    }
    @GetMapping("/company/{companyEmail}")
    public ResponseEntity<List<WorkSpacesData>> getWorkSpaces(@PathVariable("companyEmail") String companyEmail) {
        List<WorkSpacesData> workSpacesData = workspaceService.getWorkspacesRequest(companyEmail);
        return ResponseEntity.ok(workSpacesData);
    }

    @GetMapping("/{workspaceId}/uri")
    public ResponseEntity<String> getUri(@PathVariable("workspaceId") String workspaceId) {
        return ResponseEntity.ok(workspaceService.getUrl(workspaceId));
    }

    @GetMapping("/getInfoWithWorkspaceId")
    public ResponseEntity<WorkspaceInfoDto> getInfoWithWorkspaceId(@RequestParam("workspace_id") String workspaceId){
        WorkspaceInfoDto infoDtoWithWorkspaceId = obtainEmailService.getWorkspaceInfo(workspaceId);
        return ResponseEntity.ok(infoDtoWithWorkspaceId);
    }

    @GetMapping("/{workspaceId}")
    public ResponseEntity<WorkSpacesData> getWorkspaceById(@PathVariable("workspaceId") String workspaceId) {
        WorkSpacesData workspaceData = workspaceService.getWorkspaceRequest(workspaceId);
        return ResponseEntity.ok(workspaceData);
    }

    @DeleteMapping("/deleteWorkspaceById")
    public ResponseEntity<?> deletedWorkspaceByEmail(@RequestParam("email") String email) {
        obtainEmailService.deleteWorkspaceByEmail(email);
        return ResponseEntity.ok("Workspaces deleted");
    }


    @PutMapping("/updateEmail/{oldEmail}")
    public ResponseEntity<?> updateCompanyEmail(
            @PathVariable("oldEmail") String oldEmail,
            @RequestParam("newEmail") String newEmail) {
        try {
            List<Workspace> updatedWorkspaces = obtainEmailService.updateCompanyEmail(oldEmail, newEmail);
            if (updatedWorkspaces.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(updatedWorkspaces, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<Void> deleteWorkspace(@PathVariable String workspaceId) {
        workspaceService.delete(workspaceId);
        return ResponseEntity.noContent().build();
    }
}
