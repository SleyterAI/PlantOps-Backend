package com.CV.PlantOps.Production.Dto;

import com.CV.PlantOps.Products.Entity.Product;
import com.CV.PlantOps.Users.Entity.User;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductionOrderRequest(

        @NotNull(message = "El producto es obligatorio")
        Long product_id,

        @NotNull(message = "El operador es obligatorio")
        Long user_id, //operator

        @NotNull(message = "La cantidad planificada es obligatoria")
        @Positive(message = "La cantidad planificada debe ser mayor a cero")
        @Digits(integer = 11, fraction = 3)
        BigDecimal plannedQuantity,

        @NotNull(message = "La cantidad producida es obligatoria")
        @PositiveOrZero
        @Digits(integer = 11, fraction = 3)
        BigDecimal producedQuantity,

        @NotNull(message = "La fecha de producción es obligatoria")
        @PastOrPresent
        LocalDate productionDate
) {}