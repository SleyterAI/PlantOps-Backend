package com.CV.PlantOps.Quality.Controller;

import com.CV.PlantOps.Inventory.Service.HeadquarterInventoryService;
import com.CV.PlantOps.Quality.Dto.Request.QualityInspectionRequest;
import com.CV.PlantOps.Quality.Dto.Response.ImageResponse;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionResponse;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionSummaryResponse;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import com.CV.PlantOps.Quality.Service.ImageService;
import com.CV.PlantOps.Quality.Service.QualityInspectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/quality-inspections")
@RequiredArgsConstructor
public class QualityInspectionController {

    private final QualityInspectionService inspectionService;
    private final ImageService imageService;
    private final HeadquarterInventoryService hdInventoryService;

    // CREAR INSPECCIÓN
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> create(@Valid @ModelAttribute QualityInspectionRequest request) {
        /** create quality inspection */
        QualityInspection qualityInspection = inspectionService.create(request);

        /** update headquarter inventory */
        Long batchId = qualityInspection.getBatch().getId();
        BigDecimal initialQuantity = qualityInspection.getBatch().getInitialQuantity();
        BigDecimal withheldQuantity = qualityInspection.getWithheldQuantity();
        BigDecimal availableQuantity = initialQuantity.subtract(withheldQuantity);
        hdInventoryService.update(batchId, availableQuantity, withheldQuantity);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // BUSCAR TODAS LAS INSPECCIONES
    @GetMapping
    public ResponseEntity<List<QualityInspectionResponse>> findAll() {
        return ResponseEntity.ok(inspectionService.findAll());
    }

    @GetMapping("/no-dispatch")
    public ResponseEntity<List<QualityInspectionSummaryResponse>> findAllWithoutDispatch() {
        return ResponseEntity.ok(inspectionService.findAllWithoutDispatch());
    }

    @GetMapping("/dispatch")
    public ResponseEntity<List<QualityInspectionSummaryResponse>> findAllWithDispatch() {
        return ResponseEntity.ok(inspectionService.findAllWithDispatch());
    }

    @GetMapping("/available-inventory")
    public ResponseEntity<List<QualityInspectionSummaryResponse>> findAllWithAvailableInventory() {
        return ResponseEntity.ok(inspectionService.findAllWithAvailableInventory());
    }

    // BUSCAR INSPECCIÓN POR ID
    @GetMapping("/{id}")
    public ResponseEntity<QualityInspection> findById(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.findById(id));
    }

    // BUSCAR INSPECCIONES POR LOTE
    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<QualityInspectionResponse>> findByBatchId(@PathVariable Long batchId) {
        return ResponseEntity.ok(inspectionService.findByBatchId(batchId));
    }

    // BUSCAR INSPECCIONES POR INSPECTOR
    @GetMapping("/inspector/{userId}")
    public ResponseEntity<List<QualityInspectionResponse>> findByInspectorId(@PathVariable Long userId) {
        return ResponseEntity.ok(inspectionService.findByInspectorId(userId));
    }

    // OBTENER IMAGEN POR ID
    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> findImageById(@PathVariable Long imageId) {
        ImageResponse image = imageService.findById(imageId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(image.fileName())
                                .build()
                                .toString()
                )
                .body(image.data());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        inspectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
