package com.CV.PlantOps.Dashboard.Dto;

import java.time.LocalDate;

// ---------- Contexto interno para cálculos de fecha (no se expone) ----------
public record DashboardContext(
        LocalDate today,
        LocalDate expiringLimit
) {
}
