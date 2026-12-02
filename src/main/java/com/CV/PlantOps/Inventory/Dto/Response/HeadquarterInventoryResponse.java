package com.CV.PlantOps.Inventory.Dto.Response;

import com.CV.PlantOps.Inventory.Enum.FefoStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HeadquarterInventoryResponse(
        Long id,
        String locationName,
        String productName,
        BigDecimal availableQuantity,
        BigDecimal withheldQuantity,
        FefoStatus status,
        LocalDate updateDate
) {}
