package com.CV.PlantOps.Inventory.Repository;

import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HeadquarterInventoryRepository extends JpaRepository<HeadquarterInventory, Long> {

    List<HeadquarterInventory> findByLocation_Id(Long locationId);
    List<HeadquarterInventory> findByBatch_Id(Long batchId);
    boolean existsByLocation_IdAndBatch_Id(
            Long locationId,
            Long batchId
    );
}
