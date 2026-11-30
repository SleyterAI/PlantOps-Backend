package com.CV.PlantOps.Quality.Mapper;

import com.CV.PlantOps.Quality.Dto.Response.ImageResponse;
import com.CV.PlantOps.Quality.Entity.Image;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ImageMapper {
    ImageResponse toResponse(Image image);
}
