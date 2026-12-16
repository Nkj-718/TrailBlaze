
package com.trailblaze.backend.dto.catalogue;

import java.util.List;
import java.util.UUID;

public record CareerDetailResponse(
        UUID careerRoleId,
        String name,
        String slug,
        String category,
        String description,
        List<CareerSkillResponse> skills
) {}
