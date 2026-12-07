
package com.trailblaze.backend.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ExperienceRequest(

    @NotBlank
    @Size(max = 200)
    String organization,

    @NotBlank
    @Size(max = 150)
    String role,

    @Size(max = 50)
    String employmentType,

    @Size(max = 150)
    String location,

    LocalDate startDate,

    LocalDate endDate,

    boolean currentlyWorking,

    @Size(max = 5000)
    String description

) {}
