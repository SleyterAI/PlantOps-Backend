package com.CV.PlantOps.Production.Repository;

import com.CV.PlantOps.Production.Entity.ProductionOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductionOrderRepository  extends JpaRepository<ProductionOrder, Long> {
    List<ProductionOrder> findAllByOrderByProductionDateDesc();

    boolean existsByProductId(Long productId);
}
