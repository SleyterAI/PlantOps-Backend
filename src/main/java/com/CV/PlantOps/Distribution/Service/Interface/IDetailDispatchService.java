package com.CV.PlantOps.Distribution.Service.Interface;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;

import java.util.List;

public interface IDetailDispatchService {
    DetailDispatch create(DetailDispatchRequest request);

    List<DetailDispatchResponse> findAll();

    void updateStatus(Long dispatchId);
}
