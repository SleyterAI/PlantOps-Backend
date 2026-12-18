package com.CV.PlantOps.Quality.Dto.Response;

import com.CV.PlantOps.Quality.Enum.QualityStatus;

public record QualityInspectionSummaryResponse(
        Long id,
        String batchCode,
        QualityStatus result,
        String product_name
) {}
