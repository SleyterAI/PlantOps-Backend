package com.CV.PlantOps.Inventory.Service.Interface;

import com.CV.PlantOps.Inventory.Dto.Request.HeadquarterInventoryRequest;
import com.CV.PlantOps.Inventory.Dto.Response.HeadquarterInventoryResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;

import java.util.List;

public interface IHeadquarterInventoryService {

    HeadquarterInventory create(HeadquarterInventoryRequest request);
    HeadquarterInventoryResponse findById(Long id);
    List<HeadquarterInventoryResponse> findAll();
    List<HeadquarterInventoryResponse> findByLocationId(Long locationId);
    List<HeadquarterInventoryResponse> findByBatchId(Long batchId);
}
