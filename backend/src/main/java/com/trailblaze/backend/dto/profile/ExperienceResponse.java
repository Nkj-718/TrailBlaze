
package com.trailblaze.backend.dto.profile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExperienceResponse(
    UUID experienceId,
    String organization,
    String role,
    String employmentType,
    String location,
    LocalDate startDate,
    LocalDate endDate,
    boolean currentlyWorking,
    String description,
    Instant createdAt,
    Instant updatedAt
) {}
