package com.CV.PlantOps.Inventory.Service;

import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Enum.LocationType;
import com.CV.PlantOps.Distribution.Repository.BatchRepository;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Inventory.Dto.HeadquarterInventoryRequest;
import com.CV.PlantOps.Inventory.Dto.HeadquarterInventoryResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import com.CV.PlantOps.Inventory.Enum.FefoStatus;
import com.CV.PlantOps.Inventory.Mapper.HeadquarterInventoryMapper;
import com.CV.PlantOps.Inventory.Repository.HeadquarterInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HeadquarterInventoryService implements IHeadquarterInventoryService {

    private final HeadquarterInventoryRepository inventoryRepository;
    private final LocationRepository locationRepository;
    private final BatchRepository batchRepository;

    private final HeadquarterInventoryMapper inventoryMapper;

    @Override
    public HeadquarterInventoryResponse create(HeadquarterInventoryRequest request) {

        // 1. Buscar ubicación
        Location location = locationRepository.findById(request.locationId())
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada: " + request.locationId()));

        // 2. Validar que sea un almacén
        if (location.getType() != LocationType.WAREHOUSE) {
            throw new IllegalArgumentException(
                    "La ubicación debe ser de tipo WAREHOUSE"
            );
        }

        // 3. Validar que la ubicación esté activa
        if (!Boolean.TRUE.equals(location.getActive())) {
            throw new IllegalArgumentException(
                    "No se puede registrar inventario en una ubicación inactiva"
            );
        }

        // 4. Buscar lote
        Batch batch = batchRepository.findById(request.batchId()).
                orElseThrow(() -> new RuntimeException("Lote no encontrado: " + request.batchId()));

        // 5. Evitar inventario duplicado
        boolean exists = inventoryRepository
                .existsByLocation_IdAndBatch_Id(location.getId(), batch.getId());

        if (exists) {
            throw new IllegalArgumentException("El lote ya tiene un registro de inventario en esta ubicación");
        }

        // 6. Obtener cantidad inicial del lote
        BigDecimal availableQuantity = batch.getInitialQuantity();

        if (availableQuantity == null || availableQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El lote no tiene una cantidad inicial válida"
            );
        }

        // 7. Construir inventario
        HeadquarterInventory inventory = HeadquarterInventory.builder()
                .location(location)
                .batch(batch)
                .availableQuantity(availableQuantity)
                .withheldQuantity(BigDecimal.ZERO)
                .date(LocalDate.now())
                .build();

        // 8. Persistir
        HeadquarterInventory savedInventory = inventoryRepository.save(inventory);

        // 9. Convertir a Response
        return inventoryMapper.toResponse(savedInventory);
    }

    @Override
    @Transactional(readOnly = true)
    public HeadquarterInventoryResponse findById(Long id) {
        HeadquarterInventory inventory = inventoryRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Inventario no encontrado: " + id));
        return inventoryMapper.toResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeadquarterInventoryResponse> findAll() {
        return inventoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeadquarterInventoryResponse> findByLocationId(Long locationId) {
        if (!locationRepository.existsById(locationId)) {
            throw new RuntimeException("Ubicación no encontrada: " + locationId);
        }
        return inventoryMapper.toResponseList(inventoryRepository.findByLocation_Id(locationId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeadquarterInventoryResponse> findByBatchId(Long batchId) {
        if (!batchRepository.existsById(batchId)) {
            throw new RuntimeException("Lote no encontrado: " + batchId);
        }
        return inventoryMapper.toResponseList(inventoryRepository.findByBatch_Id(batchId));
    }

    private FefoStatus calculateFefoStatus(LocalDate expirationDate) {
        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        if (daysUntilExpiration <= 0) {
            return FefoStatus.VENCIDO;
        }
        if (daysUntilExpiration <= 7) {
            return FefoStatus.PROXIMO_A_VENCER;
        }
        return FefoStatus.VIGENTE;
    }

    private HeadquarterInventoryResponse toResponse(
            HeadquarterInventory inventory) {

        HeadquarterInventoryResponse response =
                inventoryMapper.toResponse(inventory);

        FefoStatus status = calculateFefoStatus(
                inventory.getBatch().getExpirationDate()
        );

        return new HeadquarterInventoryResponse(
                response.id(),
                response.locationName(),
                response.productName(),
                response.availableQuantity(),
                response.withheldQuantity(),
                status,
                response.updateDate()

        );
    }
}
