package com.CV.PlantOps.Replacements.Controller;

import com.CV.PlantOps.Replacements.Dto.ReplacementClaimRequest;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimResponse;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimUpdateRequest;
import com.CV.PlantOps.Replacements.Service.ReplacementClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/replacement-claims")
@RequiredArgsConstructor
public class ReplacementClaimController {

    private final ReplacementClaimService replacementClaimService;

    @PostMapping
    public ResponseEntity<ReplacementClaimResponse> create(
            @Valid @RequestBody ReplacementClaimRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(replacementClaimService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ReplacementClaimResponse>> findAll() {

        return ResponseEntity.ok(
                replacementClaimService.findAll()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReplacementClaimResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ReplacementClaimUpdateRequest request) {

        return ResponseEntity.ok(
                replacementClaimService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        replacementClaimService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
