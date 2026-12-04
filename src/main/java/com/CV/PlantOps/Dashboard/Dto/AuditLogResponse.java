package com.CV.PlantOps.Dashboard.Dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        String action,
        String entityName,
        Long entityId,
        String username,
        String details,
        LocalDateTime createdAt
) {
}
