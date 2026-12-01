package com.CV.PlantOps.Quality.Controller;

import com.CV.PlantOps.Quality.Dto.Request.QualityInspectionRequest;
import com.CV.PlantOps.Quality.Dto.Response.ImageResponse;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionResponse;
import com.CV.PlantOps.Quality.Service.ImageService;
import com.CV.PlantOps.Quality.Service.QualityInspectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quality-inspections")
@RequiredArgsConstructor
public class QualityInspectionController {

    private final QualityInspectionService inspectionService;
    private final ImageService imageService;

    // CREAR INSPECCIÓN
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<QualityInspectionResponse> create(@Valid @ModelAttribute QualityInspectionRequest request) {
        QualityInspectionResponse response = inspectionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // BUSCAR TODAS LAS INSPECCIONES
    @GetMapping
    public ResponseEntity<List<QualityInspectionResponse>> findAll() {
        return ResponseEntity.ok(inspectionService.findAll());
    }

    // BUSCAR INSPECCIÓN POR ID
    @GetMapping("/{id}")
    public ResponseEntity<QualityInspectionResponse> findById(@PathVariable Long id) {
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
