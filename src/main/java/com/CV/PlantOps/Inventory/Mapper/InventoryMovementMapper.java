package com.CV.PlantOps.Inventory.Mapper;

import com.CV.PlantOps.Inventory.Dto.Response.InventoryMovementResponse;
import com.CV.PlantOps.Inventory.Entity.InventoryMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMovementMapper {

    @Mapping(target = "username", source = "user.username")
    @Mapping(
            target = "productName",
            source = "detailDispatch.qualityInspection.batch.productionOrder.product.name"
    )
    @Mapping(target = "origin", source = "originWarehouse.name")
    @Mapping(target = "destination", source = "destinationWarehouse.name")
    InventoryMovementResponse toResponse(InventoryMovement movement);
}
