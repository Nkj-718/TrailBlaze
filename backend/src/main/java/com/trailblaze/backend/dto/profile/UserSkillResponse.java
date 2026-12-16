
package com.trailblaze.backend.dto.profile;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record UserSkillResponse(
    UUID userSkillId,
    UUID skillId,
    String skillName,
    String skillSlug,
    String category,
    int proficiencyLevel,
    String evidenceSource,
    BigDecimal yearsExperience,
    LocalDate lastUsedOn,
    String evidenceDescription,
    boolean verified,
    Instant createdAt,
    Instant updatedAt
) {}
