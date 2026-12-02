package com.CV.PlantOps.Inventory.Controller;

import com.CV.PlantOps.Inventory.Dto.Request.HeadquarterInventoryRequest;
import com.CV.PlantOps.Inventory.Dto.Response.HeadquarterInventoryResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import com.CV.PlantOps.Inventory.Service.HeadquarterInventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/headquarter-inventory")
@RequiredArgsConstructor
public class HeadquarterInventoryController {

    private final HeadquarterInventoryService inventoryService;

    // REGISTRAR INVENTARIO INICIAL
    @PostMapping
    public ResponseEntity<HeadquarterInventory> create(@Valid @RequestBody HeadquarterInventoryRequest request) {
        HeadquarterInventory response = inventoryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // LISTAR TODO EL INVENTARIO
    @GetMapping
    public ResponseEntity<List<HeadquarterInventoryResponse>> findAll() {
        return ResponseEntity.ok(inventoryService.findAll());
    }

    // BUSCAR INVENTARIO POR ID
    @GetMapping("/{id}")
    public ResponseEntity<HeadquarterInventoryResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.findById(id));
    }

    // CONSULTAR INVENTARIO DE UNA UBICACIÓN
    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<HeadquarterInventoryResponse>> findByLocationId(@PathVariable Long locationId) {
        return ResponseEntity.ok(inventoryService.findByLocationId(locationId));
    }

    // CONSULTAR INVENTARIO DE UN LOTE
    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<HeadquarterInventoryResponse>> findByBatchId(@PathVariable Long batchId) {
        return ResponseEntity.ok(inventoryService.findByBatchId(batchId));
    }
}
