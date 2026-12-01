package com.CV.PlantOps.Quality.Dto.Response;

import com.CV.PlantOps.Quality.Enum.QualityStatus;

import java.time.LocalDate;

public record QualityInspectionResponse(
        Long id,
        String batchCode,
        String userName,
        LocalDate inspectionDate,
        QualityStatus result,
        byte[] urlEvidence,
        String observations

) {}
