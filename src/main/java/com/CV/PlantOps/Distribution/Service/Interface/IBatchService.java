package com.CV.PlantOps.Distribution.Service.Interface;

import com.CV.PlantOps.Distribution.Dto.Request.BatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.BatchResponse;
import com.CV.PlantOps.Distribution.Entity.Batch;

import java.util.List;

public interface IBatchService {
    Batch create(BatchRequest request);

    BatchResponse findById(Long id);

    List<BatchResponse> findAll();
}
