package com.CV.PlantOps.Dashboard.Dto;

import com.CV.PlantOps.Inventory.Enum.FefoStatus;

import java.time.LocalDate;

public record BatchTrafficLightResponse(
        Long batchId,
        String batchCode,
        String productName,
        LocalDate expirationDate,
        Long daysToExpire,
        FefoStatus fefoStatus
) {
}
