
package com.trailblaze.backend.dto;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {}
