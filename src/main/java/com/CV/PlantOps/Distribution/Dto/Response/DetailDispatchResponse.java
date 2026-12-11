package com.CV.PlantOps.Distribution.Dto.Response;

import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Quality.Enum.QualityStatus;

import java.time.LocalDateTime;

public record DetailDispatchResponse(
        Long id,
        String dispatchCode,
        QualityStatus qualityResult,
        String origin,
        String destination,
        LocalDateTime departureDate,
        LocalDateTime estimatedArrivalDate,
        DispatchStatus status,
        Boolean isReplacement,
        String product_name
) {}
