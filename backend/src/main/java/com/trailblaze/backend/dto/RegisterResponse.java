
package com.trailblaze.backend.dto;

import java.time.Instant;
import java.util.UUID;

public record RegisterResponse(
    UUID userId,
    String email,
    String fullName,
    Instant createdAt
) {}
