package com.CV.PlantOps.Inventory.Entity;

import com.CV.PlantOps.Distribution.Entity.Batch;
import com.CV.PlantOps.Distribution.Entity.Location;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "headquarter_inventory",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventory_location_batch",
                        columnNames = {"location_id", "batch_id"}
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HeadquarterInventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location; //Enum type=warehouse validar

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @Column(name = "available_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal availableQuantity;

    @Column(name = "withheld_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal withheldQuantity;

    @Column(name = "date", nullable = false)
    private LocalDate date;
}
