package com.CV.PlantOps.Replacements.Service;

import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Enum.LocationType;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimRequest;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimResponse;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimUpdateRequest;
import com.CV.PlantOps.Replacements.Entity.ReplacementClaim;
import com.CV.PlantOps.Replacements.Enum.Status;
import com.CV.PlantOps.Replacements.Mapper.ReplacementClaimMapper;
import com.CV.PlantOps.Replacements.Repository.ReplacementClaimRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReplacementClaimService implements IReplacementClaimService {

    private final ReplacementClaimRepository replacementClaimRepository;
    private final DetailDispatchRepository detailDispatchRepository;
    private final LocationRepository locationRepository;
    private final ReplacementClaimMapper replacementClaimMapper;

    @Override
    @Transactional
    public ReplacementClaimResponse create(ReplacementClaimRequest request) {
        // 1. Buscar despacho
        DetailDispatch dispatch = detailDispatchRepository.findById(request.detailDispatchId())
                .orElseThrow(() -> new EntityNotFoundException("No existe DetailDispatch con ID: " + request.detailDispatchId()));

        // 2. Buscar ubicación
        Location location = locationRepository.findById(request.locationId())
                .orElseThrow(() -> new EntityNotFoundException("No existe Location con ID: " + request.locationId()));

        // 3. Validar tipo de ubicación
        if (location.getType() != LocationType.WAREHOUSE) {
            throw new IllegalArgumentException("La ubicación debe ser de tipo WAREHOUSE");
        }

        // 4. Construir reclamo
        ReplacementClaim claim = ReplacementClaim.builder()
                .dispatch(dispatch)
                .warehouse(location)
                .incidentType(request.incidentType())
                .affectedQuantity(request.affectedQuantity())
                .status(Status.RECLAMO)
                .authorizedBy(request.authorizedBy())
                .authorizationDate(LocalDateTime.now())
                .build();

        // 5. Guardar y mapear respuesta
        ReplacementClaim savedClaim = replacementClaimRepository.save(claim);
        return replacementClaimMapper.toResponse(savedClaim);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReplacementClaimResponse> findAll() {
        return replacementClaimRepository.findAll()
                .stream()
                .map(replacementClaimMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReplacementClaim findById(Long id) {
        return replacementClaimRepository.findById(id)
                .orElseThrow();
    }

    @Transactional(readOnly = true)
    public ReplacementClaim findByDispatchId(Long id) {
        return replacementClaimRepository.findByDispatch_Id(id)
                .orElseThrow(()->new RuntimeException("No se encontro el reclamo asociado al despacho"));
    }

    @Override
    @Transactional
    public ReplacementClaimResponse update(Long id, ReplacementClaimUpdateRequest request) {
        ReplacementClaim claim = replacementClaimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe ReplacementClaim con ID: " + id));

        claim.setIncidentType(request.incidentType());
        claim.setAffectedQuantity(request.affectedQuantity());
        claim.setStatus(request.status());
        claim.setAuthorizedBy(request.authorizedBy());

        ReplacementClaim updatedClaim = replacementClaimRepository.save(claim);
        return replacementClaimMapper.toResponse(updatedClaim);
    }

    @Override
    @Transactional
    public void updateReplacementStatus(Long dispatch_id, Status status) {
        ReplacementClaim claim = replacementClaimRepository
                .findByDispatch_Id(dispatch_id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontró un reclamo asociado al despacho: " + dispatch_id
                ));

        claim.setStatus(status);
        replacementClaimRepository.save(claim);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ReplacementClaim claim = replacementClaimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe ReplacementClaim con ID: " + id));
        replacementClaimRepository.delete(claim);
    }
}
