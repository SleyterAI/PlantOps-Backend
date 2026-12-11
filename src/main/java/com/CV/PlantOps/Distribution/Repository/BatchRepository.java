package com.CV.PlantOps.Distribution.Repository;

import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByBatchCode(String batchCode);
    boolean existsByProductionOrderId(Long productionOrderId);

    /** Dashboard */
    long countByExpirationDateBetween(LocalDate from, LocalDate to);

    long countByStatus(QualityStatus status);

    List<Batch> findTop10ByExpirationDateBeforeOrderByExpirationDateAsc(LocalDate date);

    List<Batch> findTop10ByExpirationDateBetweenOrderByExpirationDateAsc(LocalDate from, LocalDate to);

    List<Batch> findTop10ByStatusOrderByIdDesc(QualityStatus status);

    /** Semáforo: fetch join para evitar N+1 al resolver producto */
    @Query("""
           select b from Batch b
           left join fetch b.productionOrder po
           left join fetch po.product
           where b.expirationDate is not null
           order by b.expirationDate asc
           """)
    List<Batch> findForTrafficLight(Pageable pageable);

    @Query("""
        SELECT b
        FROM Batch b
        WHERE NOT EXISTS (
            SELECT qi.id
            FROM QualityInspection qi
            WHERE qi.batch = b
        )
    """)
    List<Batch> findAllWithoutQualityInspection();
}
