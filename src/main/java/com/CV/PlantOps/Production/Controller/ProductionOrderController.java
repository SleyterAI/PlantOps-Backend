package com.CV.PlantOps.Production.Controller;

import com.CV.PlantOps.Distribution.Dto.Request.BatchRequest;
import com.CV.PlantOps.Distribution.Service.BatchService;
import com.CV.PlantOps.Production.Dto.ProductionOrderRequest;
import com.CV.PlantOps.Production.Dto.ProductionOrderResponse;
import com.CV.PlantOps.Production.Service.ProductionOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/production-orders")
@RequiredArgsConstructor
public class ProductionOrderController {

    private final ProductionOrderService productionOrderService;
    private final BatchService batchService;

    @PostMapping
    public ResponseEntity<ProductionOrderResponse> create(@Valid @RequestBody ProductionOrderRequest request) {
        ProductionOrderResponse response = productionOrderService.create(request);
        BatchRequest batchRequest = new BatchRequest(response.id());
        batchService.create(batchRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductionOrderResponse>> findAll() {
        return ResponseEntity.ok(productionOrderService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductionOrderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productionOrderService.getById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductionOrderResponse> update(
            @PathVariable Long id, @Valid @RequestBody ProductionOrderRequest request) {
        return ResponseEntity.ok(productionOrderService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productionOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

