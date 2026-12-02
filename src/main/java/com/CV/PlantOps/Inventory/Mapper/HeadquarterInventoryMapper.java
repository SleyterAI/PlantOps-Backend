package com.CV.PlantOps.Inventory.Mapper;

import com.CV.PlantOps.Inventory.Dto.Request.HeadquarterInventoryRequest;
import com.CV.PlantOps.Inventory.Dto.Response.HeadquarterInventoryResponse;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface HeadquarterInventoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "batch", ignore = true)
    @Mapping(target = "availableQuantity", ignore = true)
    @Mapping(target = "withheldQuantity", ignore = true)
    @Mapping(target = "date", ignore = true)
    HeadquarterInventory toEntity(HeadquarterInventoryRequest request
    );

    @Mapping(target = "locationName", source = "location.name")
    @Mapping(target = "productName", source = "batch.productionOrder.product.name")
    @Mapping(target = "updateDate", source = "date")
    @Mapping(target = "status", ignore = true)
    HeadquarterInventoryResponse toResponse(HeadquarterInventory inventory);

    List<HeadquarterInventoryResponse> toResponseList(List<HeadquarterInventory> inventories);
}
