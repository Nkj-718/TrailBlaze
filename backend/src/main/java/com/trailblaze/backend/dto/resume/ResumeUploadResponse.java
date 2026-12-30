package com.trailblaze.backend.dto.resume;

import java.time.Instant;
import java.util.UUID;

public record ResumeUploadResponse(
        UUID resumeId,
        String title,
        String originalFilename,
        String fileType,
        String mimeType,
        long fileSizeBytes,
        String checksumSha256,
        String status,
        boolean primary,
        Instant uploadedAt
) {}