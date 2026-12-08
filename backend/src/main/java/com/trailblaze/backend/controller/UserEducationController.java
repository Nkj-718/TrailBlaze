
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.profile.EducationRequest;
import com.trailblaze.backend.dto.profile.EducationResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.profile.UserEducationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/education")
public class UserEducationController {

    private final UserEducationService educationService;

    public UserEducationController(UserEducationService educationService) {
        this.educationService = educationService;
    }

    @GetMapping
    public ResponseEntity<List<EducationResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                educationService.getAll(principal.userId())
        );
    }

    @PostMapping
    public ResponseEntity<EducationResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody EducationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                educationService.create(principal.userId(), request)
        );
    }

    @PutMapping("/{educationId}")
    public ResponseEntity<EducationResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID educationId,
            @Valid @RequestBody EducationRequest request) {

        return ResponseEntity.ok(
                educationService.update(principal.userId(), educationId, request)
        );
    }

    @DeleteMapping("/{educationId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID educationId) {

        educationService.delete(principal.userId(), educationId);
        return ResponseEntity.noContent().build();
    }
}
