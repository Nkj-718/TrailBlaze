
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.profile.SocialLinkRequest;
import com.trailblaze.backend.dto.profile.SocialLinkResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.profile.UserSocialLinkService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/social-links")
public class UserSocialLinkController {

    private final UserSocialLinkService socialLinkService;

    public UserSocialLinkController(UserSocialLinkService socialLinkService) {
        this.socialLinkService = socialLinkService;
    }

    @GetMapping
    public ResponseEntity<List<SocialLinkResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                socialLinkService.getAll(principal.userId())
        );
    }

    @PostMapping
    public ResponseEntity<SocialLinkResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SocialLinkRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                socialLinkService.create(principal.userId(), request)
        );
    }

    @PutMapping("/{linkId}")
    public ResponseEntity<SocialLinkResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID linkId,
            @Valid @RequestBody SocialLinkRequest request) {

        return ResponseEntity.ok(
                socialLinkService.update(principal.userId(), linkId, request)
        );
    }

    @DeleteMapping("/{linkId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID linkId) {

        socialLinkService.delete(principal.userId(), linkId);
        return ResponseEntity.noContent().build();
    }
}
