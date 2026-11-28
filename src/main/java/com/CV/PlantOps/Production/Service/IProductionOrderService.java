package com.CV.PlantOps.Production.Service;

import com.CV.PlantOps.Production.Dto.ProductionOrderRequest;
import com.CV.PlantOps.Production.Dto.ProductionOrderResponse;

import java.util.List;

public interface IProductionOrderService {

    ProductionOrderResponse create(ProductionOrderRequest request);

    List<ProductionOrderResponse> getAll();

    ProductionOrderResponse getById(Long id);

    ProductionOrderResponse update(Long id, ProductionOrderRequest request);

    void delete(Long id);
}
