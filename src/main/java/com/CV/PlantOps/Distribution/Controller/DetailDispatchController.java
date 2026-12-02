package com.CV.PlantOps.Distribution.Controller;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Service.DetailDispatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/detail-dispatch")
@RequiredArgsConstructor
public class DetailDispatchController {

    private final DetailDispatchService detailDispatchService;

    @PostMapping
    public ResponseEntity<DetailDispatchResponse> create(@Valid @RequestBody DetailDispatchRequest request) {
        DetailDispatchResponse response = detailDispatchService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<DetailDispatchResponse>> findAll() {
        return ResponseEntity.ok(detailDispatchService.findAll());
    }
}
