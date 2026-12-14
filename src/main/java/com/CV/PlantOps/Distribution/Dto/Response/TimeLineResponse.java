package com.CV.PlantOps.Distribution.Dto.Response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TimeLineResponse(
        String orderProductionCode,
        LocalDate orderProductionDate,
        BigDecimal initialQuantity,
        String qualityStatus,
        String qualityInspector,
        LocalDate qualityInspectionDate,
        BigDecimal availableQuantity,
        LocalDate inventoryDate,
        String dispatchCode,
        String dispatchStatus
        //implementar cantidad enviada
) {}
