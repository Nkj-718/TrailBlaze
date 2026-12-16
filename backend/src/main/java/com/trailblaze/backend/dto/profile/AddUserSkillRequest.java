
package com.trailblaze.backend.dto.profile;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AddUserSkillRequest(

    @NotNull
    UUID skillId,

    @Min(0)
    @Max(5)
    int proficiencyLevel,

    @Pattern(regexp = "SELF_REPORTED|ASSESSMENT|INFERRED")
    String evidenceSource,

    @DecimalMin("0.0")
    @Digits(integer = 3, fraction = 1)
    BigDecimal yearsExperience,

    LocalDate lastUsedOn,

    @Size(max = 5000)
    String evidenceDescription

) {}
