package com.CV.PlantOps.Production.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProductionOrderResponse(
        Long id,
        String product_name,
        String user_username,
        String orderCode,
        BigDecimal plannedQuantity,
        BigDecimal producedQuantity,
        LocalDate productionDate
) {}
