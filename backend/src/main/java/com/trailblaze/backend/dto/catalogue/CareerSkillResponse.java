
package com.trailblaze.backend.dto.catalogue;

import java.math.BigDecimal;
import java.util.UUID;

public record CareerSkillResponse(
        UUID skillId,
        String name,
        String slug,
        String category,
        String importance,
        BigDecimal weight,
        String rationale
) {}
