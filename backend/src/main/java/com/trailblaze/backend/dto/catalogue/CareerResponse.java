
package com.trailblaze.backend.dto.catalogue;

import java.util.UUID;

public record CareerResponse(
        UUID careerRoleId,
        String name,
        String slug,
        String category,
        String description
) {}
