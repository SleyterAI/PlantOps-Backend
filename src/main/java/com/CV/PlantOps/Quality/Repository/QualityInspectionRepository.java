package com.CV.PlantOps.Quality.Repository;

import com.CV.PlantOps.Quality.Entity.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {

    List<QualityInspection> findByBatchId(Long batchId);

    List<QualityInspection> findByInspectorId(Long inspectorId);

    Optional<QualityInspection> findByBatchIdAndId(Long batchId, Long inspectionId);

    boolean existsByBatchId(Long batchId);

    @Query("""
                SELECT qi
                FROM QualityInspection qi
                WHERE NOT EXISTS (
                    SELECT dd.id
                    FROM DetailDispatch dd
                    WHERE dd.qualityInspection.id = qi.id
                )
            """)
    List<QualityInspection> findAllWithoutDispatch();

    @Query("""
                SELECT qi
                FROM QualityInspection qi
                WHERE EXISTS (
                    SELECT dd.id
                    FROM DetailDispatch dd
                    WHERE dd.qualityInspection.id = qi.id
                )
            """)
    List<QualityInspection> findAllWithDispatch();

    @Query("""
        SELECT qi
        FROM QualityInspection qi
        WHERE EXISTS (
            SELECT 1
            FROM HeadquarterInventory hi
            WHERE hi.batch = qi.batch
            AND hi.availableQuantity > 0
        )
    """)
    List<QualityInspection> findAllWithAvailableInventory();
}
