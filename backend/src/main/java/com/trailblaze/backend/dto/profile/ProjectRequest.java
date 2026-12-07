
package com.trailblaze.backend.dto.profile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record ProjectRequest(

    @NotBlank
    @Size(max = 200)
    String title,

    @Size(max = 5000)
    String description,

    @Size(max = 150)
    String role,

    LocalDate startDate,

    LocalDate endDate,

    @Valid
    List<ProjectLinkRequest> links

) {}
