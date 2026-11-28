package com.CV.PlantOps.Distribution.Dto.Response;

import com.CV.PlantOps.Distribution.Enum.QualityStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BatchResponse(
        String batchCode,
        String productName,
        BigDecimal initialQuantity,
        LocalDate manufactureDate,
        LocalDate expirationDate,
        QualityStatus qualityStatus
) {}
