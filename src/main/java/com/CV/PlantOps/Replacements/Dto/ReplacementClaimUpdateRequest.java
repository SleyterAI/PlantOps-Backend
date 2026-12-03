package com.CV.PlantOps.Replacements.Dto;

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
        String status,

        @NotBlank
        String authorizedBy
) {}
