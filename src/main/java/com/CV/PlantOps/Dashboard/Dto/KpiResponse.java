package com.CV.PlantOps.Dashboard.Dto;

import java.math.BigDecimal;

public record KpiResponse(
        BigDecimal totalActiveStock,   // Stock total activo
        long expiringBatches,          // Próximos a vencer
        long retainedBatches,          // Lotes retenidos
        long activeDispatches,         // Despachos en ruta
        int activeAlerts               // Alertas
) {
}
