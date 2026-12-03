package com.CV.PlantOps.Replacements.Dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReplacementClaimResponse(

        Long id,
        String claimCode,
        String dispatchCode,
        String locationName,
        String incidentType,
        BigDecimal affectedQuantity,
        String status,
        String authorizedBy,
        LocalDateTime authorizationDate

) {}
