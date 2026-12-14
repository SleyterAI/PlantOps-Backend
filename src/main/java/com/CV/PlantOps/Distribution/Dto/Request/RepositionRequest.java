package com.CV.PlantOps.Distribution.Dto.Request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RepositionRequest(
        @NotNull(message = "La inspección de calidad es obligatoria")
        @Positive(message = "El ID de inspección debe ser mayor a cero")
        Long qualityInspectionId,

        @NotNull(message = "La sede de destino es obligatoria")
        @Positive(message = "El ID de destino debe ser mayor a cero")
        Long destinationHqId,

        @NotNull(message = "La fecha estimada de llegada es obligatoria")
        @Future(message = "La fecha estimada debe ser futura")
        LocalDateTime estimatedArrivalDate,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero")
        BigDecimal quantity,

        @NotNull(message = "El despacho es obligatorio")
        @Positive(message = "El ID de despacho debe ser mayor a cero")
        Long detailDispatchId
) {}
