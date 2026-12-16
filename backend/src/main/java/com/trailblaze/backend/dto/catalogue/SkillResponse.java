
package com.trailblaze.backend.dto.catalogue;

import java.util.UUID;

public record SkillResponse(
        UUID skillId,
        String name,
        String slug,
        String category,
        String description
) {}
