package com.CV.PlantOps.Distribution.Dto.Request;

import com.CV.PlantOps.Distribution.Enum.LocationType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LocationRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        String name,

        @Size(max = 250)
        String address,

        @DecimalMin(value = "-90.0")
        @DecimalMax(value = "90.0")
        @Digits(integer = 3, fraction = 7)
        BigDecimal latitude,

        @DecimalMin(value = "-180.0")
        @DecimalMax(value = "180.0")
        @Digits(integer = 3, fraction = 7)
        BigDecimal longitude,

        @Size(max = 120)
        String responsible,

        @NotNull(message = "El tipo de ubicación es obligatorio")
        LocationType type

) {}
