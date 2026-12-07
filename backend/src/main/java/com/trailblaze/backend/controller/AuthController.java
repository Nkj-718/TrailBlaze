
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.LoginRequest;
import com.trailblaze.backend.dto.LoginResponse;
import com.trailblaze.backend.dto.RegisterRequest;
import com.trailblaze.backend.dto.RegisterResponse;
import com.trailblaze.backend.dto.RefreshTokenRequest;
import com.trailblaze.backend.dto.RefreshTokenResponse;
import com.trailblaze.backend.dto.LogoutRequest;
import com.trailblaze.backend.dto.VerifyEmailRequest;
import com.trailblaze.backend.dto.ResendVerificationRequest;
import com.trailblaze.backend.dto.MessageResponse;
import com.trailblaze.backend.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request) {

        authService.verifyEmail(request.token());

        return ResponseEntity.ok(
                new MessageResponse("Email verified successfully. You can now log in.")
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<MessageResponse> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {

        authService.resendVerification(request.email());

        return ResponseEntity.ok(
                new MessageResponse(
                        "If an unverified account exists for this email, a verification link has been sent."
                )
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        return ResponseEntity.ok(
                authService.refresh(request.refreshToken())
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody LogoutRequest request) {

        authService.logout(request.refreshToken());

        return ResponseEntity.noContent().build();
    }
}
