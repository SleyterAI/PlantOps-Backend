package com.CV.PlantOps.Quality.Dto.Response;

import com.CV.PlantOps.Quality.Enum.QualityStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record QualityInspectionResponse(
        Long id,
        String batchCode,
        String userName,
        LocalDate inspectionDate,
        QualityStatus result,
        BigDecimal withheldQuantity,
        byte[] urlEvidence,
        String observations,
        String product_name
) {}
