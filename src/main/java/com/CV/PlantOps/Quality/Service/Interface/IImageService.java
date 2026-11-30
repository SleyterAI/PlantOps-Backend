package com.CV.PlantOps.Quality.Service.Interface;

import com.CV.PlantOps.Quality.Dto.Request.ImageRequest;
import com.CV.PlantOps.Quality.Dto.Response.ImageResponse;
import com.CV.PlantOps.Quality.Entity.Image;

public interface IImageService {

    Image create(ImageRequest request);
    ImageResponse findById(Long id);
}
