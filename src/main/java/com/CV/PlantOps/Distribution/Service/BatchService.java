package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Dto.Request.BatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.BatchResponse;
import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
import com.CV.PlantOps.Distribution.Mapper.BatchMapper;
import com.CV.PlantOps.Distribution.Repository.BatchRepository;
import com.CV.PlantOps.Distribution.Service.Interface.IBatchService;
import com.CV.PlantOps.Production.Entity.ProductionOrder;
import com.CV.PlantOps.Production.Repository.ProductionOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BatchService implements IBatchService {

    private final BatchRepository batchRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final BatchMapper batchMapper;

    @Override
    @CacheEvict(value = "batchs", allEntries = true)
    public Batch create(BatchRequest request) {
        ProductionOrder productionOrder = productionOrderRepository.findById(request.productionOrderId())
                        .orElseThrow(() -> new RuntimeException("Orden de producción no encontrada"));

        BigDecimal initialQuantity = productionOrder.getProducedQuantity();
        LocalDate manufactureDate = productionOrder.getProductionDate();

        Integer daysUsefulLife = productionOrder.getProduct().getDaysUsefulLife();
        LocalDate expirationDate = manufactureDate.plusDays(daysUsefulLife);

        Batch batch = Batch.builder()
                .productionOrder(productionOrder)
                .initialQuantity(initialQuantity)
                .manufactureDate(manufactureDate)
                .expirationDate(expirationDate)
                .status(QualityStatus.PENDIENTE)
                .build();
        //Batch savedBatch =
        return batchRepository.save(batch);

        //return batchMapper.toResponse(savedBatch);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "batchs", key = "#id")
    public BatchResponse findById(Long id) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lote no encontrado: " + id));
        return batchMapper.toResponse(batch);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "batchs", key = "'todos'")
    public List<BatchResponse> findAll() {
        return batchMapper.toResponseList(batchRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> findAllWithoutQualityInspection(){
        return batchMapper.toResponseList((batchRepository.findAllWithoutQualityInspection()));
    }

    public Batch getById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lote no encontrado: " + id));
    }

    public void updateQualityStatus(Long id, QualityStatus status) {
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lote no encontrado: " + id));

        batch.setStatus(status);
        batchRepository.save(batch);
    }
}
