package com.CV.PlantOps.Dashboard.Service;

import com.CV.PlantOps.Dashboard.Entity.AuditLog;
import com.CV.PlantOps.Dashboard.Repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;

    @Transactional
    public void record(String action, String entityName, Long entityId, String username, String details) {
        repository.save(AuditLog.builder()
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .username(username)
                .details(details)
                .createdAt(LocalDateTime.now())
                .build());
    }
}
