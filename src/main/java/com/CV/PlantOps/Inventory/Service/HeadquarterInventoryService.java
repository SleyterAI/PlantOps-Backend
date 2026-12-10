package com.CV.PlantOps.Inventory.Service;

import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Repository.BatchRepository;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Inventory.Dto.Request.HeadquarterInventoryRequest;
import com.CV.PlantOps.Inventory.Dto.Response.HeadquarterInventoryResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import com.CV.PlantOps.Inventory.Enum.FefoStatus;
import com.CV.PlantOps.Inventory.Mapper.HeadquarterInventoryMapper;
import com.CV.PlantOps.Inventory.Repository.HeadquarterInventoryRepository;
import com.CV.PlantOps.Inventory.Service.Interface.IHeadquarterInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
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
    @CacheEvict(value = "hdInventory", allEntries = true)
    public HeadquarterInventory create(HeadquarterInventoryRequest request) {

        Long locationId = 1L; //Por defecto to do el iventario de hd, su location se encuentra con 1L
        // 1. Buscar ubicación
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));

        // 2. Buscar lote
        Batch batch = batchRepository.findById(request.batchId()).
                orElseThrow(() -> new RuntimeException("Lote no encontrado: " + request.batchId()));

        // 3. Evitar inventario duplicado
        boolean exists = inventoryRepository.existsByLocation_IdAndBatch_Id(location.getId(), batch.getId());

        if (exists) {
            throw new IllegalArgumentException("El lote ya tiene un registro de inventario en esta ubicación");
        }

        // 4. Obtener cantidad inicial del lote
        BigDecimal availableQuantity = batch.getInitialQuantity();

        if (availableQuantity == null || availableQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El lote no tiene una cantidad inicial válida");
        }

        /*BigDecimal plannedQuantity = batch.getProductionOrder().getPlannedQuantity();
        BigDecimal initialQuantity = batch.getInitialQuantity();*/
        BigDecimal withheldQuantity = BigDecimal.ZERO;

        // 7. Construir inventario
        HeadquarterInventory inventory = HeadquarterInventory.builder()
                .location(location)
                .batch(batch)
                .availableQuantity(availableQuantity)
                .withheldQuantity(withheldQuantity)
                .date(LocalDate.now())
                .build();

        // 8. Persistir
        return inventoryRepository.save(inventory);

        // 9. Convertir a Response
        /*inventoryMapper.toResponse(savedInventory);*/
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hdInventory", key = "#id")
    public HeadquarterInventoryResponse findById(Long id) {
        HeadquarterInventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventario no encontrado: " + id));
        return inventoryMapper.toResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    /*@Cacheable(value = "hdInventory", key = "'todos'")*/
    public List<HeadquarterInventoryResponse> findAll() {

        return inventoryRepository.findAll()
                .stream()
                .sorted(
                        Comparator
                                .comparingInt(
                                        (HeadquarterInventory inventory) ->
                                                getFefoPriority(
                                                        calculateFefoStatus(
                                                                inventory.getBatch()
                                                                        .getExpirationDate()
                                                        )
                                                )
                                )
                                .thenComparing(
                                        inventory -> inventory.getBatch()
                                                .getExpirationDate()
                                )
                )
                .map(this::toResponseFefo)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hdInventory", key = "#locationId")
    public List<HeadquarterInventoryResponse> findByLocationId(Long locationId) {
        if (!locationRepository.existsById(locationId)) {
            throw new RuntimeException("Ubicación no encontrada: " + locationId);
        }
        return inventoryMapper.toResponseList(inventoryRepository.findByLocation_Id(locationId));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hdInventory", key = "#batchId")
    public HeadquarterInventoryResponse findByBatchId(Long batchId) {
        if (!batchRepository.existsById(batchId)) {
            throw new RuntimeException("Lote no encontrado: " + batchId);
        }
        return inventoryMapper.toResponse(inventoryRepository.findByBatch_Id(batchId));
    }

    private HeadquarterInventoryResponse toResponseFefo(HeadquarterInventory inventory) {
        HeadquarterInventoryResponse response = inventoryMapper.toResponse(inventory);
        FefoStatus status = calculateFefoStatus(inventory.getBatch().getExpirationDate());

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

    private int getFefoPriority(FefoStatus status) {
        return switch (status) {
            case PROXIMO_A_VENCER -> 1;
            case VIGENTE -> 2;
            case VENCIDO -> 3;
        };
    }

    public void updateAvailableQuantity(Long batchId, DetailDispatch dispatch){
        HeadquarterInventory headquarterInventory = inventoryRepository.findByBatch_Id(batchId);

       //BigDecimal hqQuantity = headquarterInventory.getAvailableQuantity(); //430
        //BigDecimal dispatchQuantity = dispatch.getQualityInspection().getBatch().getInitialQuantity(); //450

        headquarterInventory.setAvailableQuantity(BigDecimal.ZERO);
        inventoryRepository.save(headquarterInventory);
    }

    @CacheEvict(value = "hdInventory", allEntries = true)
    public void update(Long batchId, BigDecimal availableQuantity, BigDecimal withheldQuantity){
        HeadquarterInventory headquarterInventory = inventoryRepository.findByBatch_Id(batchId);

        headquarterInventory.setAvailableQuantity(availableQuantity);
        headquarterInventory.setWithheldQuantity(withheldQuantity);
        headquarterInventory.setDate(LocalDate.now());

        inventoryRepository.save(headquarterInventory);
    }
}
