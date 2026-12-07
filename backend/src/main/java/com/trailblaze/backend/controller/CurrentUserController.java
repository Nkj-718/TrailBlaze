package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.CurrentUserResponse;
import com.trailblaze.backend.security.UserPrincipal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class CurrentUserController {

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal principal) {

        CurrentUserResponse response = new CurrentUserResponse(
                principal.userId(),
                principal.email()
        );

        return ResponseEntity.ok(response);
    }
}