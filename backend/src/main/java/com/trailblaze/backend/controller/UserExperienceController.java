
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.profile.ExperienceRequest;
import com.trailblaze.backend.dto.profile.ExperienceResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.profile.UserExperienceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/experience")
public class UserExperienceController {

    private final UserExperienceService experienceService;

    public UserExperienceController(UserExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping
    public ResponseEntity<List<ExperienceResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                experienceService.getAll(principal.userId())
        );
    }

    @PostMapping
    public ResponseEntity<ExperienceResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ExperienceRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                experienceService.create(principal.userId(), request)
        );
    }

    @PutMapping("/{experienceId}")
    public ResponseEntity<ExperienceResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID experienceId,
            @Valid @RequestBody ExperienceRequest request) {

        return ResponseEntity.ok(
                experienceService.update(principal.userId(), experienceId, request)
        );
    }

    @DeleteMapping("/{experienceId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID experienceId) {

        experienceService.delete(principal.userId(), experienceId);
        return ResponseEntity.noContent().build();
    }
}
