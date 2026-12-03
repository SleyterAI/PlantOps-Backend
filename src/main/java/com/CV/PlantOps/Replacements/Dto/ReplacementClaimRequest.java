package com.CV.PlantOps.Replacements.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ReplacementClaimRequest(

        @NotNull
        Long detailDispatchId,

        @NotNull
        Long locationId,

        @NotBlank
        String incidentType,

        @NotNull
        @Positive
        BigDecimal affectedQuantity,

        @NotBlank
        String authorizedBy

) {}
