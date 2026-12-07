
package com.trailblaze.backend.dto.profile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EducationResponse(
    UUID educationId,
    String institution,
    String qualification,
    String fieldOfStudy,
    LocalDate startDate,
    LocalDate endDate,
    boolean currentlyStudying,
    String grade,
    String description,
    Instant createdAt,
    Instant updatedAt
) {}
