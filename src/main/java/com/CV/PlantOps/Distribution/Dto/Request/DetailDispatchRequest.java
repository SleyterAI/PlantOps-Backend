package com.CV.PlantOps.Distribution.Dto.Request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record DetailDispatchRequest(

        @NotNull(message = "La inspección de calidad es obligatoria")
        @Positive(message = "El ID de inspección debe ser mayor a cero")
        Long qualityInspectionId,

        @NotNull(message = "La sede de origen es obligatoria")
        @Positive(message = "El ID de origen debe ser mayor a cero")
        Long originHqId,

        @NotNull(message = "La sede de destino es obligatoria")
        @Positive(message = "El ID de destino debe ser mayor a cero")
        Long destinationHqId,

        @NotNull(message = "La fecha estimada de llegada es obligatoria")
        @Future(message = "La fecha estimada debe ser futura")
        LocalDateTime estimatedArrivalDate,

        boolean isReplacement
) {}
