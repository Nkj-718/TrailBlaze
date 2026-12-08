
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.profile.ProjectRequest;
import com.trailblaze.backend.dto.profile.ProjectResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.profile.UserProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/projects")
public class UserProjectController {

    private final UserProjectService projectService;

    public UserProjectController(UserProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                projectService.getAll(principal.userId())
        );
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                projectService.getById(principal.userId(), projectId)
        );
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProjectRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                projectService.create(principal.userId(), request)
        );
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectRequest request) {

        return ResponseEntity.ok(
                projectService.update(principal.userId(), projectId, request)
        );
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId) {

        projectService.delete(principal.userId(), projectId);
        return ResponseEntity.noContent().build();
    }
}
