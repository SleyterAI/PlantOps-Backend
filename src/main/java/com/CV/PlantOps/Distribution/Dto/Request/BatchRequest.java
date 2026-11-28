package com.CV.PlantOps.Distribution.Dto.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BatchRequest(
        @NotNull(message = "La orden de producción es obligatoria")
        @Positive(message = "El ID debe ser mayor a cero")
        Long productionOrderId
) {}
