package com.CV.PlantOps.Inventory.Dto.Request;

import jakarta.validation.constraints.NotNull;

public record InventoryMovementRequest(
        @NotNull(message = "DetailDispatchId es obligatorio")
        Long detailDispatchId
) {}
