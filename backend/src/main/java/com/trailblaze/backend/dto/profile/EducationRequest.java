
package com.trailblaze.backend.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record EducationRequest(

    @NotBlank
    @Size(max = 200)
    String institution,

    @NotBlank
    @Size(max = 150)
    String qualification,

    @Size(max = 150)
    String fieldOfStudy,

    LocalDate startDate,

    LocalDate endDate,

    boolean currentlyStudying,

    @Size(max = 50)
    String grade,

    @Size(max = 5000)
    String description

) {}
