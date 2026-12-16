
package com.trailblaze.backend.dto.catalogue;

import java.util.List;
import java.util.UUID;

public record SkillDetailResponse(
        UUID skillId,
        String name,
        String slug,
        String category,
        String description,
        List<CareerResponse> relatedCareers
) {}
