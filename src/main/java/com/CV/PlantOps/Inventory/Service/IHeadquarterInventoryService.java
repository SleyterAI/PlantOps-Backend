package com.CV.PlantOps.Inventory.Service;

import com.CV.PlantOps.Inventory.Dto.HeadquarterInventoryRequest;
import com.CV.PlantOps.Inventory.Dto.HeadquarterInventoryResponse;

import java.util.List;

public interface IHeadquarterInventoryService {

    HeadquarterInventoryResponse create(HeadquarterInventoryRequest request);
    HeadquarterInventoryResponse findById(Long id);
    List<HeadquarterInventoryResponse> findAll();
    List<HeadquarterInventoryResponse> findByLocationId(Long locationId);
    List<HeadquarterInventoryResponse> findByBatchId(Long batchId);
}
