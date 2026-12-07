
package com.trailblaze.backend.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProjectLinkRequest(

    @NotBlank
    @Pattern(
        regexp = "GITHUB|LIVE_DEMO|DOCUMENTATION|OTHER",
        message = "Invalid project link type"
    )
    String linkType,

    @Size(max = 100)
    String label,

    @NotBlank
    @Size(max = 1000)
    @Pattern(
        regexp = "^https?://\\S+$",
        message = "Link must be a valid HTTP or HTTPS URL"
    )
    String url

) {}
