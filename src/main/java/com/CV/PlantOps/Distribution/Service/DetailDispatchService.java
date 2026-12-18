package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Dto.Request.DetailDispatchRequest;
import com.CV.PlantOps.Distribution.Dto.Request.RepositionRequest;
import com.CV.PlantOps.Distribution.Dto.Response.DetailDispatchResponse;
import com.CV.PlantOps.Distribution.Dto.Response.TimeLineResponse;
import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Distribution.Enum.DriverType;
import com.CV.PlantOps.Distribution.Enum.LocationType;
import com.CV.PlantOps.Distribution.Mapper.DetailDispatchMapper;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Distribution.Service.Interface.IDetailDispatchService;
import com.CV.PlantOps.GlobalException.InsufficientStockException;
import com.CV.PlantOps.Inventory.Entity.HeadquarterInventory;
import com.CV.PlantOps.Inventory.Entity.InventoryMovement;
import com.CV.PlantOps.Inventory.Repository.HeadquarterInventoryRepository;
import com.CV.PlantOps.Inventory.Repository.InventoryMovementRepository;
import com.CV.PlantOps.Inventory.Service.HeadquarterInventoryService;
import com.CV.PlantOps.Products.Entity.Product;
import com.CV.PlantOps.Quality.Entity.QualityInspection;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
import com.CV.PlantOps.Quality.Repository.QualityInspectionRepository;
import com.CV.PlantOps.Quality.Service.QualityInspectionService;
import com.CV.PlantOps.Replacements.Entity.ReplacementClaim;
import com.CV.PlantOps.Replacements.Enum.Status;
import com.CV.PlantOps.Replacements.Repository.ReplacementClaimRepository;
import com.CV.PlantOps.Replacements.Service.ReplacementClaimService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DetailDispatchService implements IDetailDispatchService {

    private final DetailDispatchRepository detailDispatchRepository;
    private final QualityInspectionRepository qualityInspectionRepository;
    private final LocationRepository locationRepository;
    private final ReplacementClaimRepository replacementRepository;
    private final HeadquarterInventoryRepository hqRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final DetailDispatchMapper detailDispatchMapper;

    private final QualityInspectionService qualityService;
    private final LocationService locationService;
    private final ReplacementClaimService replacementService;
    private final HeadquarterInventoryService inventoryService;

    private static final Long ORIGIN_LOCATION_ID = 1L;

    @Override
    @CacheEvict(value = "detailDispatchs", allEntries = true)
    @Transactional
    public DetailDispatch createDispatch(DetailDispatchRequest request) {
        // 1. Quality inspection
        QualityInspection qualityInspection = findApprovedInspection(request.qualityInspectionId());

        // 2. Location
        Location origin = locationService.findById(ORIGIN_LOCATION_ID);
        Location destination = locationService.findById(request.destinationHqId());

        // 3. validations
        locationValidations(origin, destination);
        findAvailableInventory(origin, qualityInspection.getBatch(), request.quantity());

        // 4. Dates
        LocalDateTime departureDate = LocalDateTime.now();
        LocalDateTime estimatedArrivalDate = validateArrivalDate(request.estimatedArrivalDate(), departureDate);

        return detailDispatchRepository.save(
                buildEntityDispatch(qualityInspection, origin, destination, departureDate, estimatedArrivalDate, false));
    }

    @Override
    @CacheEvict(value = "detailDispatchs", allEntries = true)
    @Transactional
    public DetailDispatch createReposition(RepositionRequest request) {
        // 1. Quality inspection
        QualityInspection qualityInspection = findApprovedInspection(request.qualityInspectionId());

        // 2. Location
        Location origin = locationService.findById(ORIGIN_LOCATION_ID);
        Location destination = locationService.findById(request.destinationHqId());

        // 3. validations
        locationValidations(origin, destination);
        findAvailableInventory(origin, qualityInspection.getBatch(), request.quantity());

        // 4. Reposition
        ReplacementClaim claim = replacementService.findByDispatchId(request.detailDispatchId());
        validateReplacementProduct(claim, qualityInspection); // also validates status

        // 5. Dates
        LocalDateTime departureDate = LocalDateTime.now();
        LocalDateTime estimatedArrivalDate = validateArrivalDate(request.estimatedArrivalDate(), departureDate);

        return detailDispatchRepository.save(buildEntityDispatch(
                qualityInspection, origin, destination, departureDate, estimatedArrivalDate, true));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "detailDispatchs", key = "'todos'")
    public List<DetailDispatchResponse> findAll() {
        return detailDispatchRepository.findAll()
                .stream()
                .map(detailDispatchMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TimeLineResponse getTimeLineData(Long dispatchId){
        DetailDispatch dispatch = detailDispatchRepository.findById(dispatchId)
                .orElseThrow(() -> new RuntimeException(
                        "Despacho no encontrado"));

        InventoryMovement inventoryMovement = inventoryMovementRepository.findByDetailDispatch_Id(dispatchId);

        Long locationId = dispatch.getOriginHeadquarter().getId();
        Long batchId = dispatch.getQualityInspection().getBatch().getId();

        HeadquarterInventory hqInventory = hqRepository.findInventoryByLocationAndBatch(locationId, batchId)
                .orElseThrow(() -> new RuntimeException(
                        "No existe inventario del lote " + batchId + " en la sede " + locationId));
        /**implementar cantidad q se envia por lotes <no se envia todo el lote>*/

        return detailDispatchMapper.toTimeLine(dispatch, hqInventory, inventoryMovement);
    }

    @Override
    @Transactional
    @CacheEvict(value = "detailDispatchs", allEntries = true)
    public void updateStatus(Long dispatchId) {
        DetailDispatch dispatch = detailDispatchRepository.findById(dispatchId)
                .orElseThrow(() -> new IllegalArgumentException("el despacho no fue encontrado: update detail service"));

        if (dispatch.getStatus() != DispatchStatus.EN_TRANSITO) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        if (dispatch.getEstimatedArrivalDate().isAfter(now)) {
            return;
        }

        dispatch.setStatus(DispatchStatus.RECIBIDO);
    }

    @Transactional
    public void updateIsReplacement(Long dispatchId){
        DetailDispatch dispatch = detailDispatchRepository.findById(dispatchId)
                .orElseThrow(() -> new IllegalArgumentException("el despacho no fue encontrado: update replacement service"));

        dispatch.setIsReplacement(false);
        detailDispatchRepository.save(dispatch);
    }

    private QualityInspection findApprovedInspection(Long inspectionId) {
        QualityInspection inspection = qualityService.findById(inspectionId);
        if (inspection.getResult() != QualityStatus.APROBADO) {
            throw new IllegalArgumentException("La inspección de calidad no está aprobada");
        }
        return inspection;
    }

    private void locationValidations(Location origin, Location destination) {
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

    /**
     * Obtiene el inventario del lote en la sede de origen (con bloqueo, porque se va a consumir)
     * y valida que haya stock suficiente para la cantidad solicitada.
     */
    private HeadquarterInventory findAvailableInventory(Location origin, Batch batch, BigDecimal requestedQuantity) {
        HeadquarterInventory inventory = hqRepository
                .findByLocationIdAndBatchId(origin.getId(), batch.getId())
                .orElseThrow(() -> new InsufficientStockException(
                        "No existe inventario del lote " + batch.getBatchCode()
                                + " en la sede de origen " + origin.getName()));

        BigDecimal available = inventory.getAvailableQuantity();

        if (available == null || available.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InsufficientStockException(
                    "No hay stock disponible del lote " + batch.getBatchCode()
                            + " (" + batch.getProductionOrder().getProduct().getName() + ")"
                            + " en la sede de origen " + origin.getName()
                            + ". Cantidad disponible: " + available);
        }

        if (requestedQuantity == null || requestedQuantity.compareTo(available) > 0) {
            throw new InsufficientStockException(
                    "Cantidad solicitada (" + requestedQuantity + ") mayor al stock disponible ("
                            + available + ") del lote " + batch.getBatchCode());
        }

        return inventory;
    }

    /**
     * Verifica que el lote de la reposición pertenezca al mismo producto
     * que el lote del despacho original del reclamo.
     */
    private void validateReplacementProduct(ReplacementClaim claim, QualityInspection newInspection) {
        Product originalProduct = claim.getDispatch()
                .getQualityInspection()
                .getBatch()
                .getProductionOrder()
                .getProduct();

        Product replacementProduct = newInspection.getBatch()
                .getProductionOrder()
                .getProduct();

        if (!Objects.equals(originalProduct.getId(), replacementProduct.getId())) {
            throw new IllegalArgumentException(
                    "La reposición debe ser del mismo producto. Original: " + originalProduct.getName()
                            + ", reposición: " + replacementProduct.getName());
        }

        if(claim.getStatus() == Status.SOLUCIONADO){
            throw new IllegalArgumentException("Reposicion ya SOLUCIONADA");
        }
    }

    private DetailDispatch buildEntityDispatch(QualityInspection inspection, Location origin, Location destination,
                                         LocalDateTime departure, LocalDateTime estimatedArrival,
                                         boolean isReplacement) {
        return DetailDispatch.builder()
                .qualityInspection(inspection)
                .originHeadquarter(origin)
                .destinationHeadquarter(destination)
                .departureDate(departure)
                .estimatedArrivalDate(estimatedArrival)
                .driverType(DriverType.MEDIA.getRate())
                .status(DispatchStatus.EN_TRANSITO)
                .isReplacement(isReplacement)
                .build();
    }

    private LocalDateTime validateArrivalDate(LocalDateTime estimatedArrival, LocalDateTime departure) {
        if (estimatedArrival == null) {
            throw new IllegalArgumentException("La fecha estimada de llegada es obligatoria");
        }

        if (!estimatedArrival.isAfter(departure)) {
            throw new IllegalArgumentException(
                    "La fecha estimada de llegada debe ser posterior a la fecha de salida");
        }

        return estimatedArrival;
    }
}
