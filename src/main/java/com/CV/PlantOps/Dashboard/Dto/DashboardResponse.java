package com.CV.PlantOps.Dashboard.Dto;

import java.util.List;

// ---------- Respuesta principal ----------
public record DashboardResponse(
        KpiResponse kpis,
        List<SiteStockResponse> stockBySite,
        List<BatchTrafficLightResponse> batches,
        List<AlertResponse> alerts
) {}

