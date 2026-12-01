package com.CV.PlantOps.Products.Dto;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull Long productId,
        @NotNull Boolean newActive
) {}
