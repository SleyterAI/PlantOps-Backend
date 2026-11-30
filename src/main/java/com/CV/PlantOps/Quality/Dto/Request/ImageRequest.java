package com.CV.PlantOps.Quality.Dto.Request;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record ImageRequest(
        @NotNull(message = "La imagen es obligatoria")
        MultipartFile file
) {}
