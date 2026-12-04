package com.CV.PlantOps.Dashboard.Controller;

import com.CV.PlantOps.Dashboard.Dto.*;
import com.CV.PlantOps.Dashboard.Service.DashboardService;
import com.CV.PlantOps.Dashboard.Service.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final DashboardService dashboardService;
    private final ReportExportService exportService;

    @GetMapping
    public DashboardResponse getDashboard() {
        return dashboardService.getDashboard();
    }

    @GetMapping("/kpis")
    public KpiResponse getKpis() {
        return dashboardService.getKpis();
    }

    @GetMapping("/stock-by-site")
    public List<SiteStockResponse> getStockBySite() {
        return dashboardService.getStockBySite();
    }

    @GetMapping("/batches/traffic-light")
    public List<BatchTrafficLightResponse> getTrafficLight() {
        return dashboardService.getTrafficLight();
    }

    @GetMapping("/alerts")
    public List<AlertResponse> getAlerts() {
        return dashboardService.getAlerts();
    }

    @GetMapping("/audit")
    public Page<AuditLogResponse> getAudit(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return dashboardService.getAudit(from, to, pageable);
    }

    @GetMapping(value = "/export/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportPdf() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dashboard.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(exportService.exportPdf());
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dashboard.xlsx")
                .contentType(XLSX)
                .body(exportService.exportExcel());
    }
}
