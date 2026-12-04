package com.CV.PlantOps.Dashboard.Dto;

import java.time.LocalDateTime;

public record AlertResponse(
        String severity,      // CRITICAL, WARNING, INFO
        String type,          // LOTE_VENCIDO, LOTE_RETENIDO, DESPACHO_CON_DIFERENCIAS...
        String message,
        Long referenceId,
        LocalDateTime generatedAt
) {
}
