package com.CV.PlantOps.Quality.Mapper;

import com.CV.PlantOps.Quality.Dto.Request.QualityInspectionRequest;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionResponse;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionSummaryResponse;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface QualityInspectionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "batch", ignore = true)
    @Mapping(target = "inspector", ignore = true)
    @Mapping(target = "inspectionDate", ignore = true)
    @Mapping(target = "urlEvidence", ignore = true)
    QualityInspection toEntity(QualityInspectionRequest request);

    @Mapping(target = "batchCode", source = "batch.batchCode")
    @Mapping(target = "userName", source = "inspector.username")
    @Mapping(target = "withheldQuantity", source = "withheldQuantity")
    @Mapping(target = "urlEvidence", source = "urlEvidence.data")
    @Mapping(target = "product_name", source = "batch.productionOrder.product.name")
    @Mapping(
            target = "observations",
            expression = "java(inspection.getObservations() != null && !inspection.getObservations().isBlank() ? inspection.getObservations() : \"No se encontraron observaciones\")"
    )
    QualityInspectionResponse toResponse(QualityInspection inspection);

    List<QualityInspectionResponse> toResponseList(List<QualityInspection> inspections);

    @Mapping(target = "batchCode", source = "batch.batchCode")
    @Mapping(target = "product_name", source = "batch.productionOrder.product.name")
    QualityInspectionSummaryResponse toSummary(QualityInspection inspection);

    List<QualityInspectionSummaryResponse> toSummaryList(List<QualityInspection> inspections);
}
