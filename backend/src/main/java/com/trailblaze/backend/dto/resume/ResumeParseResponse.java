package com.trailblaze.backend.dto.resume;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ResumeParseResponse(
        UUID resumeId,
        String status,
        Instant parsedAt,
        Map<String, Object> parsedData
) {}
