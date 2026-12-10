package com.CV.PlantOps.Distribution.Controller;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Service.DetailDispatchService;
import com.CV.PlantOps.Inventory.Dto.Request.InventoryMovementRequest;
import com.CV.PlantOps.Inventory.Service.HeadquarterInventoryService;
import com.CV.PlantOps.Inventory.Service.InventoryMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/detail-dispatch")
@RequiredArgsConstructor
public class DetailDispatchController {

    private final DetailDispatchService detailDispatchService;
    private final InventoryMovementService inventoryMovementService;
    private final HeadquarterInventoryService hdInventoryService;

    @PostMapping
    public ResponseEntity<Void> create(Authentication authentication, @Valid @RequestBody DetailDispatchRequest request) {
        /** create detail dispatch */
        DetailDispatch response = detailDispatchService.create(request);

        /** create inventory movement*/
        InventoryMovementRequest invRequest = new InventoryMovementRequest(response.getId());
        Long batchId = response.getQualityInspection().getBatch().getId();
        inventoryMovementService.create(authentication, invRequest, batchId);

        /** update headquarter inventory */
        hdInventoryService.updateAvailableQuantity(batchId, response);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<List<DetailDispatchResponse>> findAll() {
        return ResponseEntity.ok(detailDispatchService.findAll());
    }
}
