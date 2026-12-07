
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.CurrentUserResponse;
import com.trailblaze.backend.dto.UserProfileRequest;
import com.trailblaze.backend.dto.UserProfileResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class CurrentUserController {

    private final UserProfileService profileService;

    public CurrentUserController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal principal) {

        CurrentUserResponse response = new CurrentUserResponse(
                principal.userId(),
                principal.email()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                profileService.getProfile(principal.userId())
        );
    }

    @PutMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UserProfileRequest request) {

        return ResponseEntity.ok(
                profileService.updateProfile(principal.userId(), request)
        );
    }
}
