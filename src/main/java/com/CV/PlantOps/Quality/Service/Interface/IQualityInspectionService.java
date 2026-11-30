package com.CV.PlantOps.Quality.Service.Interface;

import com.CV.PlantOps.Quality.Dto.Request.QualityInspectionRequest;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionResponse;

import java.util.List;

public interface IQualityInspectionService {

    QualityInspectionResponse create(QualityInspectionRequest request);
    QualityInspectionResponse findById(Long id);
    List<QualityInspectionResponse> findAll();
    List<QualityInspectionResponse> findByBatchId(Long batchId);
    List<QualityInspectionResponse> findByInspectorId(Long userId);
}
