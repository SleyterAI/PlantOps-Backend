package com.CV.PlantOps.Distribution.Controller;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Request.DispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Request.RepositionRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Dto.Response.TimeLineResponse;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Service.DetailDispatchService;
import com.CV.PlantOps.Inventory.Dto.Request.InventoryMovementRequest;
import com.CV.PlantOps.Inventory.Service.HeadquarterInventoryService;
import com.CV.PlantOps.Inventory.Service.InventoryMovementService;
import com.CV.PlantOps.Replacements.Enum.Status;
import com.CV.PlantOps.Replacements.Service.ReplacementClaimService;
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
    private final ReplacementClaimService replacementClaimService;

    @PostMapping("/dispatch")
    public ResponseEntity<Void> createDispatch(Authentication authentication, @Valid @RequestBody DetailDispatchRequest request) {
        /** create detail dispatch */
        DetailDispatch response = detailDispatchService.createDispatch(request);

        /** create inventory movement*/
        Long detailDispatchId = response.getId();
        Long batchId = response.getQualityInspection().getBatch().getId();
        inventoryMovementService.create(authentication, detailDispatchId, batchId, request.quantity());

        /** update headquarter inventory */
        hdInventoryService.updateAvailableQuantity(batchId, response, request.quantity());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/reposition")
    public ResponseEntity<Void> createReposition(Authentication authentication, @Valid @RequestBody RepositionRequest request) {
        /** create detail dispatch */
        DetailDispatch response = detailDispatchService.createReposition(request);

        /** create inventory movement*/
        Long detailDispatchId = response.getId();
        Long batchId = response.getQualityInspection().getBatch().getId();
        inventoryMovementService.create(authentication, detailDispatchId, batchId, request.quantity());

        /** update headquarter inventory */
        hdInventoryService.updateAvailableQuantity(batchId, response, request.quantity());

        /** update replacement status */
        replacementClaimService.updateReplacementStatus(request.detailDispatchId(), Status.SOLUCIONADO);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<List<DetailDispatchResponse>> findAll() {
        return ResponseEntity.ok(detailDispatchService.findAll());
    }

    @PostMapping("/traceability")
    public ResponseEntity<TimeLineResponse> getTimeLine(@Valid @RequestBody DispatchRequest request) {
        return ResponseEntity.ok(detailDispatchService.getTimeLineData(request.dispatchId()));
    }
}
