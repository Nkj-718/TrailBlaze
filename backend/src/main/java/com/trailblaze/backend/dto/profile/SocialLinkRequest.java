
package com.trailblaze.backend.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SocialLinkRequest(

    @NotBlank
    @Pattern(
        regexp = "GITHUB|LINKEDIN|LEETCODE|HACKERRANK|CODEFORCES|PORTFOLIO|OTHER",
        message = "Unsupported social platform"
    )
    String platform,

    @NotBlank
    @Size(max = 500)
    @Pattern(
        regexp = "^https?://\\S+$",
        message = "Profile URL must use HTTP or HTTPS"
    )
    String profileUrl

) {}
