package com.CV.PlantOps.Distribution.Mapper;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Dto.Response.TimeLineResponse;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import com.CV.PlantOps.Inventory.Entity.InventoryMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface DetailDispatchMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dispatchCode", ignore = true)
    @Mapping(target = "qualityInspection", ignore = true)
    @Mapping(target = "originHeadquarter", ignore = true)
    @Mapping(target = "destinationHeadquarter", ignore = true)
    @Mapping(target = "departureDate", ignore = true)
    @Mapping(target = "estimatedArrivalDate", ignore = true)
    @Mapping(target = "driverType", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "isReplacement", ignore = true)
    DetailDispatch toEntity(DetailDispatchRequest request);

    @Mapping(target = "dispatchCode", source = "dispatchCode")
    @Mapping(target = "qualityResult", source = "qualityInspection.result")
    @Mapping(target = "origin", source = "originHeadquarter.name")
    @Mapping(target = "destination", source = "destinationHeadquarter.name")
    @Mapping(target = "product_name", source = "qualityInspection.batch.productionOrder.product.name")
    DetailDispatchResponse toResponse(DetailDispatch detailDispatch);

    List<DetailDispatchResponse> toResponseList(List<DetailDispatch> detailDispatches);

    @Mapping(target = "orderProductionCode", source = "dispatch.qualityInspection.batch.productionOrder.orderCode")
    @Mapping(target = "orderProductionDate", source = "dispatch.qualityInspection.batch.productionOrder.productionDate")
    @Mapping(target = "initialQuantity", source = "dispatch.qualityInspection.batch.initialQuantity")
    @Mapping(target = "qualityStatus", source = "dispatch.qualityInspection.result")
    @Mapping(target = "qualityInspector", source = "dispatch.qualityInspection.inspector.username")
    @Mapping(target = "qualityInspectionDate", source = "dispatch.qualityInspection.inspectionDate")
    @Mapping(target = "availableQuantity", source = "hqInventory.availableQuantity")
    @Mapping(target = "inventoryDate", source = "hqInventory.date")
    @Mapping(target = "dispatchCode", source = "dispatch.dispatchCode")
    @Mapping(target = "dispatchStatus", source = "dispatch.status")
    @Mapping(target = "dispatchQuantity", source = "inventoryMovement.quantity")
    TimeLineResponse toTimeLine(DetailDispatch dispatch, HeadquarterInventory hqInventory, InventoryMovement inventoryMovement);
}
