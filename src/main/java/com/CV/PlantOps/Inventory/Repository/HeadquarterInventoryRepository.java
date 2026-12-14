package com.CV.PlantOps.Inventory.Repository;

import com.CV.PlantOps.Dashboard.Dto.SiteStockResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface HeadquarterInventoryRepository extends JpaRepository<HeadquarterInventory, Long> {

    List<HeadquarterInventory> findByLocation_Id(Long locationId);
    HeadquarterInventory findByBatch_Id(Long batchId);
    boolean existsByLocation_IdAndBatch_Id(
            Long locationId,
            Long batchId
    );

    /** Dashboard */
    @Query("""
           select sum(h.availableQuantity)
           from HeadquarterInventory h
           join h.location l
           where l.active = true
           """)
    BigDecimal sumAvailableStock();

    @Query("""
           select new com.CV.PlantOps.Dashboard.Dto.SiteStockResponse(
                  l.id, l.name, sum(h.availableQuantity))
           from HeadquarterInventory h
           join h.location l
           where l.active = true
           group by l.id, l.name
           order by l.name
           """)
    List<SiteStockResponse> findStockBySite();

    /**  others */

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HeadquarterInventory> findByLocationIdAndBatchId(Long locationId, Long batchId);

    @Query("""
            SELECT hi
            FROM HeadquarterInventory hi
            WHERE hi.location.id = :locationId
              AND hi.batch.id = :batchId
            """)
    Optional<HeadquarterInventory> findInventoryByLocationAndBatch(
            @Param("locationId") Long locationId,
            @Param("batchId") Long batchId);
}
