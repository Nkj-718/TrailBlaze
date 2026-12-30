package com.trailblaze.backend.dto.resume;

import java.time.Instant;

public record ResumeParserAccessResponse(
        String url,
        Instant expiresAt
) {}
