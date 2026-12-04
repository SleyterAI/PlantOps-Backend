package com.CV.PlantOps.Dashboard.Mapper;

import com.CV.PlantOps.Dashboard.Dto.AuditLogResponse;
import com.CV.PlantOps.Dashboard.Dto.BatchTrafficLightResponse;
import com.CV.PlantOps.Dashboard.Dto.DashboardContext;
import com.CV.PlantOps.Dashboard.Entity.AuditLog;
import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Inventory.Enum.FefoStatus;
import org.mapstruct.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DashboardMapper {

    @Mapping(target = "batchId", source = "id")
    @Mapping(target = "productName", source = "productionOrder.product.name")
    @Mapping(target = "daysToExpire", source = "expirationDate", qualifiedByName = "daysToExpire")
    @Mapping(target = "fefoStatus", source = "expirationDate", qualifiedByName = "fefoStatus")
    BatchTrafficLightResponse toTrafficLight(Batch batch, @Context DashboardContext ctx);

    AuditLogResponse toAuditResponse(AuditLog log);

    @Named("daysToExpire")
    default Long daysToExpire(LocalDate expirationDate, @Context DashboardContext ctx) {
        if (expirationDate == null) return null;
        return ChronoUnit.DAYS.between(ctx.today(), expirationDate);
    }

    @Named("fefoStatus")
    default FefoStatus fefoStatus(LocalDate expirationDate, @Context DashboardContext ctx) {
        if (expirationDate == null) return null;
        if (expirationDate.isBefore(ctx.today())) return FefoStatus.VENCIDO;
        if (!expirationDate.isAfter(ctx.expiringLimit())) return FefoStatus.PROXIMO_A_VENCER;
        return FefoStatus.VIGENTE;
    }
}
