package com.trailblaze.backend.dto;

import java.util.UUID;

public record CurrentUserResponse(
        UUID userId,
        String email
) {}