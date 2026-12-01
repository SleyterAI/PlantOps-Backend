package com.CV.PlantOps.Inventory.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record HeadquarterInventoryRequest(

        @NotNull(message = "La ubicación es obligatoria")
        @Positive(message = "El ID de ubicación debe ser mayor a cero")
        Long locationId,

        @NotNull(message = "El lote es obligatorio")
        @Positive(message = "El ID del lote debe ser mayor a cero")
        Long batchId

) {}
