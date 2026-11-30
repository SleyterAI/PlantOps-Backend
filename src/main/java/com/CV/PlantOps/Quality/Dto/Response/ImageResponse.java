package com.CV.PlantOps.Quality.Dto.Response;

public record ImageResponse(
        String fileName,
        String contentType,
        byte[] data
) {}
