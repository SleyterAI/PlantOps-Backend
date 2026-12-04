package com.CV.PlantOps.Dashboard.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs", indexes = @Index(name = "idx_audit_created", columnList = "created_at"))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String action;       // CREATE, UPDATE, APPROVE, DISPATCH, RETAIN...

    @Column(name = "entity_name", nullable = false, length = 60)
    private String entityName;   // Batch, DetailDispatch, ...

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(length = 60)
    private String username;

    @Column(length = 1000)
    private String details;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
