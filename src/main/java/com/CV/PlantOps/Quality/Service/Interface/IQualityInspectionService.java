package com.CV.PlantOps.Quality.Service.Interface;

import com.CV.PlantOps.Quality.Dto.Request.QualityInspectionRequest;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionResponse;
import com.CV.PlantOps.Quality.Entity.QualityInspection;

import java.util.List;

public interface IQualityInspectionService {

    QualityInspection create(QualityInspectionRequest request);
    QualityInspectionResponse findById(Long id);
    List<QualityInspectionResponse> findAll();
    List<QualityInspectionResponse> findByBatchId(Long batchId);
    List<QualityInspectionResponse> findByInspectorId(Long userId);
}
