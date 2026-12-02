package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Distribution.Enum.DriverType;
import com.CV.PlantOps.Distribution.Enum.LocationType;
import com.CV.PlantOps.Distribution.Mapper.DetailDispatchMapper;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Distribution.Service.Interface.IDetailDispatchService;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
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
    public DetailDispatch create(DetailDispatchRequest request) {

        // 1. Quality inspection
        QualityInspection qualityInspection = qualityInspectionRepository.findById(request.qualityInspectionId())
                        .orElseThrow(() -> new RuntimeException("No se encontró la inspección de calidad con ID: " + request.qualityInspectionId()));

        if (qualityInspection.getResult() != QualityStatus.APROBADO){
            throw new IllegalArgumentException("Inspeccion de calidad no aprobada");
        }

        // 2. Origin location
        Long locationOriginId = 1L;
        Location origin = locationRepository.findById(locationOriginId)
                .orElseThrow(() -> new RuntimeException("No se encontró la sede de origen con ID: " + locationOriginId));

        // 3. Destination location
        Location destination = locationRepository.findById(request.destinationHqId())
                .orElseThrow(() -> new RuntimeException("No se encontró la sede de destino con ID: " + request.destinationHqId()));

        // 4. validations
        locationValidations(origin, destination);

        /** Dates */
        LocalDateTime departureDate = LocalDateTime.now();
        LocalDateTime estimatedArrivalDate = request.estimatedArrivalDate();
        if (!estimatedArrivalDate.isAfter(departureDate)) {
            throw new IllegalArgumentException("La fecha estimada de llegada debe ser posterior a la fecha de salida");
        }

        // Build detailDispatch
        DetailDispatch detailDispatch = DetailDispatch.builder()
                .qualityInspection(qualityInspection)
                .originHeadquarter(origin)
                .destinationHeadquarter(destination)
                .departureDate(departureDate)
                .estimatedArrivalDate(estimatedArrivalDate)
                .driverType(DriverType.MEDIA.getRate())
                .status(DispatchStatus.EN_TRANSITO)
                .isReplacement(false)
                .build();

        // Save
        //DetailDispatch saved =
                return detailDispatchRepository.save(detailDispatch);

        // Response
        /*return detailDispatchMapper.toResponse(saved);*/
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetailDispatchResponse> findAll() {
        return detailDispatchRepository.findAll()
                .stream()
                .map(detailDispatchMapper::toResponse)
                .toList();
    }

    private void locationValidations(Location origin, Location destination){
        if (origin.getType() == destination.getType()) {
            throw new IllegalArgumentException("El origen y el destino deben ser de distintos (WAREHOUSE - HEADQUARTER)");
        }

        if (origin.getId().equals(destination.getId())) {
            throw new IllegalArgumentException("La sede de origen y destino no pueden ser iguales");
        }

        if (!Boolean.TRUE.equals(origin.getActive())) {
            throw new IllegalArgumentException("La sede de origen se encuentra inactiva");
        }

        if (!Boolean.TRUE.equals(destination.getActive())) {
            throw new IllegalArgumentException("La sede de destino se encuentra inactiva");
        }
    }
}
