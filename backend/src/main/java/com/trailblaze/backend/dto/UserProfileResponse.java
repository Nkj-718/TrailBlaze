
package com.trailblaze.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID profileId,
        String email,
        String fullName,
        String currentEducation,
        String fieldOfStudy,
        BigDecimal yearsOfExperience,
        String presentRole,
        String targetCareerRole,
        String city,
        String country,
        String bio,
        boolean onboardingCompleted,
        Instant createdAt,
        Instant updatedAt
) {}
