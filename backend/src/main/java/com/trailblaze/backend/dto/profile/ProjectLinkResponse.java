
package com.trailblaze.backend.dto.profile;

import java.util.UUID;

public record ProjectLinkResponse(
    UUID projectLinkId,
    String linkType,
    String label,
    String url
) {}
