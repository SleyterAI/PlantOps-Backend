package com.CV.PlantOps.Quality.Service;

import com.CV.PlantOps.Dashboard.Service.AuditService;
import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Products.Exceptions.ProductNotFoundException;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionSummaryResponse;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
import com.CV.PlantOps.Distribution.Repository.BatchRepository;
import com.CV.PlantOps.Distribution.Service.BatchService;
import com.CV.PlantOps.Quality.Dto.Request.ImageRequest;
import com.CV.PlantOps.Quality.Dto.Request.QualityInspectionRequest;
import com.CV.PlantOps.Quality.Dto.Response.QualityInspectionResponse;
import com.CV.PlantOps.Quality.Entity.Image;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import com.CV.PlantOps.Quality.Mapper.QualityInspectionMapper;
import com.CV.PlantOps.Quality.Repository.QualityInspectionRepository;
import com.CV.PlantOps.Quality.Service.Interface.IQualityInspectionService;
import com.CV.PlantOps.Users.Entity.User;
import com.CV.PlantOps.Users.Enum.Role;
import com.CV.PlantOps.Users.Repository.UserRepository;
import com.CV.PlantOps.Users.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class QualityInspectionService implements IQualityInspectionService {

    private final QualityInspectionRepository inspectionRepository;
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;

    private final QualityInspectionMapper inspectionMapper;
    private final BatchService batchService;
    private final UserService userService;
    private final ImageService imageService;

    private final AuditService auditService;

    @Override
    @CacheEvict(value = "qualityInspections", allEntries = true)
    public QualityInspection create(QualityInspectionRequest request) {

        Batch batch = batchService.getById(request.batchId());
        User inspector = userService.getUserById(request.userId());

        // validations
        if (inspectionRepository.existsByBatchId(request.batchId())){
            throw new IllegalArgumentException("Este lote ya tiene su inspeccion de calidad");
        }
        /*
        if (batch.getStatus() != QualityStatus.PENDIENTE){
            throw new IllegalArgumentException("El lote ya tiene inspeccion ");
        }*/

        if (inspector.getRole() != Role.CALIDAD &&
                inspector.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("El usuario no tiene el rol");
        }

        // Image
        Image evidence = imageService.create(new ImageRequest(request.file()));

        // Inspection
        QualityInspection inspection = QualityInspection.builder()
                .batch(batch)
                .inspector(inspector)
                .inspectionDate(LocalDate.now())
                .result(request.result())
                .withheldQuantity(request.withheldQuantity())
                .observations(request.observations())
                .urlEvidence(evidence)
                .build();


        batchService.updateQualityStatus(request.batchId(), request.result());

        auditService.record("APPROVE", "Batch", batch.getId(), "sleyter prueba", "Lote aprobado por calidad");

        //return inspectionMapper.toResponse(savedInspection);
        return inspectionRepository.save(inspection);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "qualityInspections", key = "#id")
    public QualityInspection findById(Long id) {
        return inspectionRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Inspección no encontrada: " + id));

        //return inspectionMapper.toResponse(inspection);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "qualityInspections", key = "'todos'")
    public List<QualityInspectionResponse> findAll() {
        return inspectionMapper.toResponseList(inspectionRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<QualityInspectionSummaryResponse> findAllWithoutDispatch() {
        return inspectionMapper.toSummaryList(inspectionRepository.findAllWithoutDispatch());
    }

    @Transactional(readOnly = true)
    public List<QualityInspectionSummaryResponse> findAllWithDispatch() {
        return inspectionMapper.toSummaryList(inspectionRepository.findAllWithDispatch());
    }

    @Transactional(readOnly = true)
    public List<QualityInspectionSummaryResponse> findAllWithAvailableInventory() {
        return inspectionMapper.toSummaryList(inspectionRepository.findAllWithAvailableInventory());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "qualityInspections", key = "#batchId")
    public List<QualityInspectionResponse> findByBatchId(Long batchId) {
        if (!batchRepository.existsById(batchId)) {
            throw new RuntimeException("Lote no encontrado: " + batchId);
        }
        return inspectionMapper.toResponseList(inspectionRepository.findByBatchId(batchId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "qualityInspections", key = "#inspectorId")
    public List<QualityInspectionResponse> findByInspectorId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("Usuario no encontrado: " + userId);
        }
        return inspectionMapper.toResponseList(inspectionRepository.findByInspectorId(userId));
    }

    @Transactional
    @CacheEvict(value = "qualityInspections", allEntries = true)
    public void delete(Long id) {
        QualityInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Inspection not found with id: " + id
                ));

        inspectionRepository.delete(inspection);
    }

    public void updateQualityStatus(Long id, QualityStatus status){

    }
}
