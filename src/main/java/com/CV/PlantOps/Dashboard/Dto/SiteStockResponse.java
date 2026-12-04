package com.CV.PlantOps.Dashboard.Dto;

import java.math.BigDecimal;

public record SiteStockResponse(
        Long locationId,
        String locationName,
        BigDecimal availableQuantity
) {
}
