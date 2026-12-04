
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.LoginRequest;
import com.trailblaze.backend.dto.LoginResponse;
import com.trailblaze.backend.dto.RegisterRequest;
import com.trailblaze.backend.dto.RegisterResponse;
import com.trailblaze.backend.service.AuthService;
import com.trailblaze.backend.dto.RefreshTokenRequest;
import com.trailblaze.backend.dto.RefreshTokenResponse;
import com.trailblaze.backend.dto.LogoutRequest;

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

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(
        @Valid @RequestBody RefreshTokenRequest request) {

            RefreshTokenResponse response = authService.refresh(request.refreshToken());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody LogoutRequest request) {
            
        authService.logout(request.refreshToken());
    
        return ResponseEntity.noContent().build();
    }
}
