package com.CV.PlantOps.Distribution.Controller;

import com.CV.PlantOps.Distribution.Dto.Request.BatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.BatchResponse;
import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Distribution.Service.BatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @PostMapping
    public ResponseEntity<Batch> create(@Valid @RequestBody BatchRequest request) {
        Batch response = batchService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BatchResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(batchService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<BatchResponse>> findAll() {
        return ResponseEntity.ok(batchService.findAll());
    }

    @GetMapping("/no-quality")
    public ResponseEntity<List<BatchResponse>> findAllWithoutQualityInspection() {
        return ResponseEntity.ok(batchService.findAllWithoutQualityInspection());
    }
}
