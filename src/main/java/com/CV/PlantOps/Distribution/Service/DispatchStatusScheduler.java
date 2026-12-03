package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Distribution.Service.Interface.IDetailDispatchService;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DispatchStatusScheduler {

    @Value("${dispatch.delivery.batch-size:100}")
    private int batchSize;

    private final DetailDispatchRepository detailDispatchRepository;
    private final IDetailDispatchService dispatchService;

    @Scheduled(fixedDelayString = "${dispatch.delivery.check-interval-ms:5000}")
    public void processUpdates() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("Ejecutando job de entrega. now={}", now);

        List<Long> ids = detailDispatchRepository.findIdsDueForDelivery(
                DispatchStatus.EN_TRANSITO, now, PageRequest.of(0, batchSize));

        if (ids.isEmpty()) {
            log.info("No hay despachos vencidos para procesar");
        }

        log.info("Despachos vencidos encontrados: {} -> {}", ids.size(), ids);

        for (Long id : ids) {
            try {
                dispatchService.updateStatus(id);
            } catch (Exception ex) {
                log.error("Error actualizando despacho {}", id, ex);
            }
        }
    }
}
