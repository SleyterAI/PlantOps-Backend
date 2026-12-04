package com.CV.PlantOps.Dashboard.Dto;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.dashboard")
public record DashboardProperties(
        String companyName,
        int expiringDays,
        int listLimit
) {}
