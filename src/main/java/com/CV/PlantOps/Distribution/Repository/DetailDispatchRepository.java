package com.CV.PlantOps.Distribution.Repository;

import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetailDispatchRepository extends JpaRepository<DetailDispatch, Long> {
}
