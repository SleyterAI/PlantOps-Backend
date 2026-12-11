package com.CV.PlantOps.Distribution.Service.Interface;

import com.CV.PlantOps.Distribution.Dto.Request.LocationRequest;
import com.CV.PlantOps.Distribution.Dto.Response.LocationResponse;
import com.CV.PlantOps.Distribution.Entity.Location;

import java.util.List;

public interface ILocationService {

    LocationResponse create(LocationRequest request);

    Location findById(Long id);

    List<LocationResponse> findAll();

    List<LocationResponse> findAllActive();

    LocationResponse update(Long id, LocationRequest request);

    void deactivate(Long id);

    void activate(Long id);
}
