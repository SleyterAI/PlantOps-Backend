package com.CV.PlantOps.Distribution.Dto.Response;

import com.CV.PlantOps.Distribution.Enum.LocationType;

import java.math.BigDecimal;

public record LocationResponse(
        Long id,
        String locationCode,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String responsible,
        LocationType type,
        Boolean active
) {}
