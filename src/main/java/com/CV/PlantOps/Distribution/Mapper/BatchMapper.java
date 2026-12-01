package com.CV.PlantOps.Distribution.Mapper;

import com.CV.PlantOps.Distribution.Dto.Request.BatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.BatchResponse;
import com.CV.PlantOps.Distribution.Entity.Batch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface BatchMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "batchCode", ignore = true)
    @Mapping(target = "productionOrder", ignore = true)
    @Mapping(target = "initialQuantity", ignore = true)
    @Mapping(target = "manufactureDate", ignore = true)
    @Mapping(target = "expirationDate", ignore = true)
    @Mapping(target = "status", ignore = true)
    Batch toEntity(BatchRequest request);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "batchCode", source = "batchCode")
    @Mapping(target = "productName", source = "productionOrder.product.name")
    @Mapping(target = "initialQuantity", source = "initialQuantity")
    @Mapping(target = "manufactureDate", source = "manufactureDate")
    @Mapping(target = "expirationDate", source = "expirationDate")
    @Mapping(target = "qualityStatus", source = "status")
    BatchResponse toResponse(Batch batch);

    List<BatchResponse> toResponseList(List<Batch> batches);
}
