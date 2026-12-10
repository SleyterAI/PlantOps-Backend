package com.CV.PlantOps.Quality.Dto.Request;

import com.CV.PlantOps.Quality.Enum.QualityStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public record QualityInspectionRequest(

        @NotNull(message = "El lote es obligatorio")
        @Positive(message = "El ID del lote debe ser mayor a cero")
        Long batchId,

        @NotNull(message = "El inspector es obligatorio")
        @Positive(message = "El ID del usuario debe ser mayor a cero")
        Long userId,

        @NotNull(message = "El resultado de la inspección es obligatorio")
        QualityStatus result,

        @NotNull(message = "Cantidad retenida ingresar")
        BigDecimal withheldQuantity,

        @Size(max = 1000, message = "Las observaciones no pueden superar los 1000 caracteres")
        String observations,

        @NotNull(message = "La evidencia fotográfica es obligatoria")
        MultipartFile file

) {}