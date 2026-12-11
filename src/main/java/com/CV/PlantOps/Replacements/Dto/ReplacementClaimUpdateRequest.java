package com.CV.PlantOps.Replacements.Dto;

import com.CV.PlantOps.Replacements.Enum.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ReplacementClaimUpdateRequest(

        @NotBlank
        String incidentType,

        @NotNull
        @Positive
        BigDecimal affectedQuantity,

        @NotBlank
        Status status,

        @NotBlank
        String authorizedBy
) {}
