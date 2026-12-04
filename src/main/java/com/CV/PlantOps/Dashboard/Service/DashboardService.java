package com.CV.PlantOps.Dashboard.Service;

import com.CV.PlantOps.Dashboard.Dto.*;
import com.CV.PlantOps.Dashboard.Mapper.DashboardMapper;
import com.CV.PlantOps.Dashboard.Repository.AuditLogRepository;
import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import com.CV.PlantOps.Distribution.Repository.BatchRepository;
import com.CV.PlantOps.Distribution.Repository.DetailDispatchRepository;
import com.CV.PlantOps.Inventory.Repository.HeadquarterInventoryRepository;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final HeadquarterInventoryRepository inventoryRepository;
    private final BatchRepository batchRepository;
    private final DetailDispatchRepository dispatchRepository;
    private final AuditLogRepository auditLogRepository;
    private final DashboardMapper mapper;
    private final DashboardProperties props;

    public DashboardResponse getDashboard() {
        DashboardContext ctx = context();
        List<AlertResponse> alerts = buildAlerts(ctx);

        List<BatchTrafficLightResponse> traffic = batchRepository
                .findForTrafficLight(PageRequest.of(0, props.listLimit()))
                .stream()
                .map(b -> mapper.toTrafficLight(b, ctx))
                .toList();

        return new DashboardResponse(
                buildKpis(ctx, alerts.size()),
                inventoryRepository.findStockBySite(),
                traffic,
                alerts
        );
    }

    public KpiResponse getKpis() {
        DashboardContext ctx = context();
        return buildKpis(ctx, buildAlerts(ctx).size());
    }

    public List<SiteStockResponse> getStockBySite() {
        return inventoryRepository.findStockBySite();
    }

    public List<BatchTrafficLightResponse> getTrafficLight() {
        DashboardContext ctx = context();
        return batchRepository.findForTrafficLight(PageRequest.of(0, props.listLimit()))
                .stream()
                .map(b -> mapper.toTrafficLight(b, ctx))
                .toList();
    }

    public List<AlertResponse> getAlerts() {
        return buildAlerts(context());
    }

    public Page<AuditLogResponse> getAudit(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return auditLogRepository.findByCreatedAtBetween(from, to, pageable)
                .map(mapper::toAuditResponse);
    }

    // ---------- Privados ----------

    private DashboardContext context() {
        LocalDate today = LocalDate.now();
        return new DashboardContext(today, today.plusDays(props.expiringDays()));
    }

    private KpiResponse buildKpis(DashboardContext ctx, int activeAlerts) {
        return new KpiResponse(
                Objects.requireNonNullElse(inventoryRepository.sumAvailableStock(), BigDecimal.ZERO),
                batchRepository.countByExpirationDateBetween(ctx.today(), ctx.expiringLimit()),
                batchRepository.countByStatus(QualityStatus.RETENIDO),
                dispatchRepository.countByStatus(DispatchStatus.EN_TRANSITO),
                activeAlerts
        );
    }

    /**
     * Alertas calculadas en tiempo real sobre los datos actuales.
     * Más adelante, si necesitas historial o "marcar como leída",
     * persístelas en una tabla y crea los registros desde los eventos.
     */
    private List<AlertResponse> buildAlerts(DashboardContext ctx) {
        LocalDateTime now = LocalDateTime.now();
        List<AlertResponse> alerts = new ArrayList<>();

        batchRepository.findTop10ByExpirationDateBeforeOrderByExpirationDateAsc(ctx.today())
                .forEach(b -> alerts.add(new AlertResponse(
                        "CRITICAL", "LOTE_VENCIDO",
                        "Lote " + b.getBatchCode() + " vencido y bloqueado",
                        b.getId(), now)));

        batchRepository.findTop10ByExpirationDateBetweenOrderByExpirationDateAsc(ctx.today(), ctx.expiringLimit())
                .forEach(b -> alerts.add(new AlertResponse(
                        "WARNING", "LOTE_PROXIMO_VENCER",
                        "Lote " + b.getBatchCode() + " próximo a vencer",
                        b.getId(), now)));

        batchRepository.findTop10ByStatusOrderByIdDesc(QualityStatus.RETENIDO)
                .forEach(b -> alerts.add(new AlertResponse(
                        "WARNING", "LOTE_RETENIDO",
                        "Lote " + b.getBatchCode() + " retenido por calidad",
                        b.getId(), now)));

        dispatchRepository.findTop10ByStatusOrderByIdDesc(DispatchStatus.CON_DIFERENCIAS)
                .forEach(d -> alerts.add(new AlertResponse(
                        "CRITICAL", "DESPACHO_CON_DIFERENCIAS",
                        "Despacho " + d.getDispatchCode() + " con diferencias",
                        d.getId(), now)));

        return alerts;
    }
}
