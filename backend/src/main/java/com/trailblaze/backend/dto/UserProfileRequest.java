
package com.trailblaze.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UserProfileRequest(

        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 150, message = "Full name must be between 2 and 150 characters")
        String fullName,

        @NotBlank(message = "Education is required")
        @Size(max = 150)
        String currentEducation,

        @NotBlank(message = "Field of study is required")
        @Size(max = 150)
        String fieldOfStudy,

        @NotNull(message = "Years of experience is required")
        @DecimalMin(value = "0.0", message = "Experience cannot be negative")
        @Digits(integer = 3, fraction = 1, message = "Experience must have at most one decimal place")
        BigDecimal yearsOfExperience,

        @Size(max = 150)
        String presentRole,

        @NotBlank(message = "Target career role is required")
        @Size(max = 150)
        String targetCareerRole,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String country,

        @Size(max = 2000)
        String bio

) {}
