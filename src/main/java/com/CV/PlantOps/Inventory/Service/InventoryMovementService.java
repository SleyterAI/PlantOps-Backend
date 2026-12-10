package com.CV.PlantOps.Inventory.Service;

import com.CV.PlantOps.Auth.Entity.CustomUserDetails;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Inventory.Dto.Request.InventoryMovementRequest;
import com.CV.PlantOps.Inventory.Dto.Response.InventoryMovementResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import com.CV.PlantOps.Inventory.Entity.InventoryMovement;
import com.CV.PlantOps.Inventory.Enum.MovementType;
import com.CV.PlantOps.Inventory.Mapper.InventoryMovementMapper;
import com.CV.PlantOps.Inventory.Repository.HeadquarterInventoryRepository;
import com.CV.PlantOps.Inventory.Repository.InventoryMovementRepository;
import com.CV.PlantOps.Inventory.Service.Interface.IInventoryMovementService;
import com.CV.PlantOps.Users.Entity.User;
import com.CV.PlantOps.Users.Repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryMovementService implements IInventoryMovementService {

    private static final Long DEFAULT_USER_ID = 0L;

    private final InventoryMovementRepository inventoryMovementRepository;
    private final HeadquarterInventoryRepository hdInventoryRepository;
    private final DetailDispatchRepository detailDispatchRepository;
    private final UserRepository userRepository;
    private final InventoryMovementMapper inventoryMovementMapper;

    @Override
    @Transactional
    @CacheEvict(value = "invMovements", allEntries = true)
    public InventoryMovement create(Authentication authentication, InventoryMovementRequest request, Long batchId) {
        // 1. User
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new AccessDeniedException("Usuario no autenticado");
        }
        Long userId = userDetails.getId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("No existe el usuario con ID: " + DEFAULT_USER_ID));

        // 2. Detail dispatch
        DetailDispatch detailDispatch = detailDispatchRepository.findById(request.detailDispatchId())
                .orElseThrow(() -> new EntityNotFoundException("No existe DetailDispatch con ID: " + request.detailDispatchId()));

        // 3. Build inventory movement
        HeadquarterInventory headquarterInventory = hdInventoryRepository.findByBatch_Id(batchId);
        BigDecimal quantity = headquarterInventory.getAvailableQuantity();

        InventoryMovement movement = InventoryMovement.builder()
                .user(user)
                .detailDispatch(detailDispatch)
                .originWarehouse(detailDispatch.getOriginHeadquarter())
                .destinationWarehouse(detailDispatch.getDestinationHeadquarter())
                .type(MovementType.SALIDA)
                .quantity(quantity)
                .date(LocalDateTime.now())
                .build();

        // 4. Guardar
        return inventoryMovementRepository.save(movement);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "invMovements", key = "'todos'")
    public List<InventoryMovementResponse> findAll() {
        return inventoryMovementRepository.findAll()
                .stream()
                .map(inventoryMovementMapper::toResponse)
                .toList();
    }
}
