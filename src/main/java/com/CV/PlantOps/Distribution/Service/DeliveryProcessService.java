package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Request.RepositionRequest;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Inventory.Service.HeadquarterInventoryService;
import com.CV.PlantOps.Inventory.Service.InventoryMovementService;
import com.CV.PlantOps.Replacements.Enum.Status;
import com.CV.PlantOps.Replacements.Service.ReplacementClaimService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryProcessService {

    private final DetailDispatchService detailDispatchService;
    private final InventoryMovementService inventoryMovementService;
    private final HeadquarterInventoryService hqInventoryService;
    private final ReplacementClaimService replacementClaimService;

    @Transactional
    @CacheEvict(value = {"detailDispatchs", "invMovements"}, allEntries = true)
    public void processDispatch(Authentication authentication, DetailDispatchRequest request) {
        // 1. Crear el despacho
        DetailDispatch dispatch = detailDispatchService.createDispatch(request);

        Long dispatchId = dispatch.getId();
        Long batchId = dispatch.getQualityInspection().getBatch().getId();
        BigDecimal quantity = request.quantity();

        // 2. Registrar el movimiento de inventario
        inventoryMovementService.create(authentication, dispatchId, batchId, quantity);

        // 3. Descontar stock en la sede de origen
        hqInventoryService.updateAvailableQuantity(batchId, quantity);

        log.info("Despacho procesado. Despacho={}, lote={}, cantidad={}", dispatchId, batchId, quantity);
    }

    @Transactional
    @CacheEvict(value = {"detailDispatchs", "invMovements"}, allEntries = true)
    public void processReposition(Authentication authentication, RepositionRequest request) {
        // 1. Crear el despacho
        DetailDispatch dispatch = detailDispatchService.createReposition(request);

        Long dispatchId = dispatch.getId();
        Long batchId = dispatch.getQualityInspection().getBatch().getId();
        BigDecimal quantity = request.quantity();

        // 2. Registrar el movimiento de inventario
        inventoryMovementService.create(authentication, dispatchId, batchId, quantity);

        // 3. Descontar stock en la sede de origen
        hqInventoryService.updateAvailableQuantity(batchId, quantity);

        // 4. Marcar la reposición como solucionada
        replacementClaimService.updateReplacementStatus(request.detailDispatchId(), Status.SOLUCIONADO);

        log.info("Reposición procesada. Despacho={}, lote={}, cantidad={}", dispatchId, batchId, quantity);
    }
}
