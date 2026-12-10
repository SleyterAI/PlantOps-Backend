package com.CV.PlantOps.Quality.Entity;

import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Quality.Enum.QualityStatus;
import com.CV.PlantOps.Users.Entity.User;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "quality_inspection")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QualityInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User inspector;

    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;

    @Column(name = "result", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private QualityStatus result;

    @PositiveOrZero
    @Column(name = "withheld_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal withheldQuantity;

    @Column(name = "observations", length = 1000)
    private String observations;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "image_id", nullable = false, unique = true)
    private Image urlEvidence; //image
}
