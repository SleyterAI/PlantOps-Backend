package com.CV.PlantOps.Inventory.Service.Interface;

import com.CV.PlantOps.Inventory.Dto.Request.InventoryMovementRequest;
import com.CV.PlantOps.Inventory.Dto.Response.InventoryMovementResponse;
import com.CV.PlantOps.Inventory.Entity.InventoryMovement;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.util.List;

public interface IInventoryMovementService {
    InventoryMovement create(Authentication authentication, Long detailDispatchId, Long batchId, BigDecimal quantity);
    List<InventoryMovementResponse> findAll();
}
