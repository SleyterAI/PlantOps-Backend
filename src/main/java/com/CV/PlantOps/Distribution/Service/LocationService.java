package com.CV.PlantOps.Distribution.Service;

import com.CV.PlantOps.Distribution.Dto.Request.LocationRequest;
import com.CV.PlantOps.Distribution.Dto.Response.LocationResponse;
import com.CV.PlantOps.Distribution.Entity.Location;
import com.CV.PlantOps.Distribution.Mapper.LocationMapper;
import com.CV.PlantOps.Distribution.Repository.LocationRepository;
import com.CV.PlantOps.Distribution.Service.Interface.ILocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LocationService implements ILocationService {

    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;

    @Override
    @CacheEvict(value = "locations", allEntries = true)
    public LocationResponse create(LocationRequest request) {

        // 1. Validar nombre duplicado
        if (locationRepository.existsByNameIgnoreCase(request.name())) {
            throw new IllegalArgumentException(
                    "Ya existe una ubicación con ese nombre"
            );
        }

        // 2. Convertir Request a Entity
        Location location = locationMapper.toEntity(request);

        // 3. Valores administrados por el backend
        location.setActive(true);

        // 4. Persistir
        Location savedLocation = locationRepository.save(location);

        // 5. Convertir a Response
        return locationMapper.toResponse(savedLocation);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "locations", key = "#id")
    public LocationResponse findById(Long id) {
        Location location = findLocationOrThrow(id);
        return locationMapper.toResponse(location);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "locations", key = "'todos'")
    public List<LocationResponse> findAll() {
        return locationMapper.toResponseList(locationRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocationResponse> findAllActive() {
        return locationMapper.toResponseList(locationRepository.findByActiveTrue());
    }

    @Override
    @CacheEvict(value = "locations", allEntries = true)
    public LocationResponse update(Long id, LocationRequest request) {
        Location location = findLocationOrThrow(id);

        if (locationRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new IllegalArgumentException("Ya existe otra ubicación con ese nombre");
        }

        locationMapper.updateEntity(request, location);
        Location updatedLocation = locationRepository.save(location);
        return locationMapper.toResponse(updatedLocation);
    }

    @Override
    public void deactivate(Long id) {
        Location location = findLocationOrThrow(id);
        location.setActive(false);
        locationRepository.save(location);
    }

    @Override
    public void activate(Long id) {
        Location location = findLocationOrThrow(id);
        location.setActive(true);
        locationRepository.save(location);
    }

    private Location findLocationOrThrow(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada: " + id));
    }
}
