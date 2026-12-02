package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Distribution.Enum.LocationType;
import com.CV.PlantOps.Distribution.Mapper.DetailDispatchMapper;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Distribution.Service.Interface.IDetailDispatchService;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import com.CV.PlantOps.Quality.Repository.QualityInspectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class DetailDispatchService implements IDetailDispatchService {

    private final DetailDispatchRepository detailDispatchRepository;
    private final QualityInspectionRepository qualityInspectionRepository;
    private final LocationRepository locationRepository;
    private final DetailDispatchMapper detailDispatchMapper;

    @Override
    public DetailDispatchResponse create(DetailDispatchRequest request) {

        // 1. Buscar inspección de calidad
        QualityInspection qualityInspection =
                qualityInspectionRepository.findById(request.qualityInspectionId())
                        .orElseThrow(() -> new RuntimeException(
                                "No se encontró la inspección de calidad con ID: " + request.qualityInspectionId()));

        // 2. Buscar sede de origen
        Location origin = locationRepository.findById(request.originHqId())
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró la sede de origen con ID: " + request.originHqId()));

        // 3. Buscar sede de destino
        Location destination = locationRepository.findById(request.destinationHqId())
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró la sede de destino con ID: " + request.destinationHqId()));

        // 4. Validar que ambas ubicaciones sean sedes principales
        if (origin.getType() != LocationType.HEADQUARTER) {
            throw new IllegalArgumentException("La ubicación de origen debe ser una sede principal");
        }

        if (destination.getType() != LocationType.WAREHOUSE) {
            throw new IllegalArgumentException("La ubicación de destino debe ser un almacen");
        }

        // 5. Validar que origen y destino sean diferentes
        if (origin.getId().equals(destination.getId())) {
            throw new IllegalArgumentException("La sede de origen y destino no pueden ser iguales");
        }

        // 6. Validar que las sedes estén activas
        if (!Boolean.TRUE.equals(origin.getActive())) {
            throw new IllegalArgumentException("La sede de origen se encuentra inactiva");
        }

        if (!Boolean.TRUE.equals(destination.getActive())) {
            throw new IllegalArgumentException("La sede de destino se encuentra inactiva");
        }

        // 7. Obtener fecha de salida
        LocalDateTime departureDate = LocalDateTime.now();

        // 8. Obtener fecha estimada de llegada
        LocalDateTime estimatedArrivalDate = request.estimatedArrivalDate();

        // 9. Validar que la llegada sea posterior a la salida
        if (!estimatedArrivalDate.isAfter(departureDate)) {
            throw new IllegalArgumentException("La fecha estimada de llegada debe ser posterior a la fecha de salida");
        }

        // 10. Construir despacho
        DetailDispatch detailDispatch = DetailDispatch.builder()
                .qualityInspection(qualityInspection)
                .originHeadquarter(origin)
                .destinationHeadquarter(destination)
                .departureDate(departureDate)
                .estimatedArrivalDate(estimatedArrivalDate)
                .receptionDate(estimatedArrivalDate)
                .status(DispatchStatus.EN_TRANSITO)
                .isReplacement(request.isReplacement())
                .build();

        // 11. Guardar
        DetailDispatch saved = detailDispatchRepository.save(detailDispatch);

        // 12. Retornar response
        return detailDispatchMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetailDispatchResponse> findAll() {

        return detailDispatchRepository.findAll()
                .stream()
                .map(detailDispatchMapper::toResponse)
                .toList();
    }
}
