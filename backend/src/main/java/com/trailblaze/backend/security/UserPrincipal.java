package com.trailblaze.backend.security;

import java.util.UUID;

public record UserPrincipal(
        UUID userId,
        String email
) {}