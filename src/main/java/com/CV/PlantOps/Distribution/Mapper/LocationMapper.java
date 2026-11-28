package com.CV.PlantOps.Distribution.Mapper;

import com.CV.PlantOps.Distribution.Dto.Request.LocationRequest;
import com.CV.PlantOps.Distribution.Dto.Response.LocationResponse;
import com.CV.PlantOps.Distribution.Entity.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface LocationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "locationCode", ignore = true)
    @Mapping(target = "active", ignore = true)
    Location toEntity(LocationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "locationCode", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(
            LocationRequest request,
            @MappingTarget Location location
    );

    LocationResponse toResponse(Location location);

    List<LocationResponse> toResponseList(List<Location> locations);
}
