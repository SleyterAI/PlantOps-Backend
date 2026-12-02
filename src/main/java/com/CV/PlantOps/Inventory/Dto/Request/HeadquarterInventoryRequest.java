package com.CV.PlantOps.Inventory.Dto.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record HeadquarterInventoryRequest(
        @NotNull(message = "El lote es obligatorio")
        @Positive(message = "El ID del lote debe ser mayor a cero")
        Long batchId
) {}
