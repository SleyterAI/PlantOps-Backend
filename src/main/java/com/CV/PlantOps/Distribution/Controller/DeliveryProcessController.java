package com.CV.PlantOps.Distribution.Controller;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Request.RepositionRequest;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Service.DeliveryProcessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/delivery")
@RequiredArgsConstructor
public class DeliveryProcessController {

    private final DeliveryProcessService service;

    @PostMapping("/dispatch")
    public ResponseEntity<Void> processDispatch(Authentication authentication, @Valid @RequestBody DetailDispatchRequest request) {
        service.processDispatch(authentication, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/reposition")
    public ResponseEntity<Void> processReposition(Authentication authentication, @Valid @RequestBody RepositionRequest request) {
        service.processReposition(authentication, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
