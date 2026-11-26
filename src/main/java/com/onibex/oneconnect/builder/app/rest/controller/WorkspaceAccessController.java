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
import com.onibex.oneconnect.builder.app.rest.security.CustomRoleFilter;
import com.onibex.oneconnect.builder.domain.workspace.model.WorkspaceAccess;
import com.onibex.oneconnect.builder.domain.workspace.service.impl.WorkspaceAccessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/v1/access")
public class WorkspaceAccessController {
    private final WorkspaceAccessService workspaceAccessService;
    private final CustomRoleFilter customRoleFilter;
    public WorkspaceAccessController(WorkspaceAccessService workspaceAccessService, CustomRoleFilter customRoleFilter){
        this.workspaceAccessService = workspaceAccessService;
        this.customRoleFilter = customRoleFilter;
    }
    @PostMapping("/new-access")
    public ResponseEntity<String> addWorkspaceAccess(@Valid @RequestBody WorkspaceAccessRequest workspaceAccessRequest, @RequestHeader("roles") String roles) {

        if (customRoleFilter.hasRoleAdmin(roles)){
            workspaceAccessService.addEmailAccess(workspaceAccessRequest);
            return ResponseEntity.ok("User added");
        }else {
            return new ResponseEntity<String>("Unauthorized", HttpStatus.UNAUTHORIZED);
        }
    }

    @GetMapping("/{workspaceId}")
    public ResponseEntity<List<WorkspaceAccess>> getUsersWithAccess(@PathVariable("workspaceId") String workspaceId) {
        List<WorkspaceAccess> usersWithAccess = workspaceAccessService.findAllByWorkspaceId(workspaceId);

        return ResponseEntity.ok(usersWithAccess);

    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUserFromAccess(@PathVariable("id") String id, @RequestHeader("roles") String roles) {
        if (customRoleFilter.hasRoleAdmin(roles)){
            workspaceAccessService.deleteUserById(id);
            return ResponseEntity.ok("User deleted successfully");
        }else {
            return new ResponseEntity<String>("Unauthorized", HttpStatus.UNAUTHORIZED);
        }


    }
}
