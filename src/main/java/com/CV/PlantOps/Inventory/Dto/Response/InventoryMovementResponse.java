package com.CV.PlantOps.Inventory.Dto.Response;

import com.CV.PlantOps.Inventory.Enum.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryMovementResponse(
        Long id,
        String username,
        String productName,
        String origin,
        String destination,
        MovementType type,
        BigDecimal quantity,
        LocalDateTime date
) {}
