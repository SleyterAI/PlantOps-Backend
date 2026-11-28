package com.CV.PlantOps.Production.Mapper;

import com.CV.PlantOps.Production.Dto.ProductionOrderRequest;
import com.CV.PlantOps.Production.Dto.ProductionOrderResponse;
import com.CV.PlantOps.Production.Entity.ProductionOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductionOrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderCode", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    ProductionOrder toEntity(ProductionOrderRequest request);

    @Mapping(target = "product_name", source = "product.name")
    @Mapping(target = "user_username", source = "user.username")
    ProductionOrderResponse toResponse(ProductionOrder productionOrder);

    List<ProductionOrderResponse> toResponseList(List<ProductionOrder> productionOrders);
}
