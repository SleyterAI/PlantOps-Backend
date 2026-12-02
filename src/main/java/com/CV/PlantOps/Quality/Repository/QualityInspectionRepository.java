package com.CV.PlantOps.Quality.Repository;

import com.CV.PlantOps.Quality.Entity.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {

    List<QualityInspection> findByBatchId(Long batchId);
    List<QualityInspection> findByInspectorId(Long inspectorId);
    Optional<QualityInspection> findByBatchIdAndId(Long batchId, Long inspectionId);
    boolean existsByBatchId(Long batchId);
}
