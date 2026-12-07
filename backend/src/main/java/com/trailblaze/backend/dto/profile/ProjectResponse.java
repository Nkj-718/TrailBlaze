
package com.trailblaze.backend.dto.profile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ProjectResponse(
    UUID projectId,
    String title,
    String description,
    String role,
    LocalDate startDate,
    LocalDate endDate,
    List<ProjectLinkResponse> links,
    Instant createdAt,
    Instant updatedAt
) {}
