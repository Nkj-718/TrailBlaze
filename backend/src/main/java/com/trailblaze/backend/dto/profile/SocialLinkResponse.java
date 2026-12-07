
package com.trailblaze.backend.dto.profile;

import java.time.Instant;
import java.util.UUID;

public record SocialLinkResponse(
    UUID socialLinkId,
    String platform,
    String profileUrl,
    Instant createdAt,
    Instant updatedAt
) {}
