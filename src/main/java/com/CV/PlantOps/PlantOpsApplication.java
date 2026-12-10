package com.CV.PlantOps;

import com.CV.PlantOps.Dashboard.Dto.DashboardProperties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
@ConfigurationPropertiesScan
public class PlantOpsApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlantOpsApplication.class, args);
	}

}
