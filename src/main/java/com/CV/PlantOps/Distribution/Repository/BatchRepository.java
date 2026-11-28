package com.CV.PlantOps.Distribution.Repository;

import com.CV.PlantOps.Distribution.Entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByBatchCode(String batchCode);
    boolean existsByProductionOrderId(Long productionOrderId);
}
