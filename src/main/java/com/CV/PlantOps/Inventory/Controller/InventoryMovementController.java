package com.CV.PlantOps.Inventory.Controller;

import com.CV.PlantOps.Inventory.Dto.Response.InventoryMovementResponse;
import com.CV.PlantOps.Inventory.Service.InventoryMovementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory-movements")
@RequiredArgsConstructor
public class InventoryMovementController {
    private final InventoryMovementService inventoryMovementService;

    @GetMapping
    public ResponseEntity<List<InventoryMovementResponse>> findAll() {
        List<InventoryMovementResponse> response = inventoryMovementService.findAll();
        return ResponseEntity.ok(response);
    }
}
