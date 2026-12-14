package com.CV.PlantOps.Distribution.Repository;

import com.CV.PlantOps.Distribution.Entity.DetailDispatch;
import com.CV.PlantOps.Distribution.Enum.DispatchStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DetailDispatchRepository extends JpaRepository<DetailDispatch, Long> {
    @Query("""
           select d.id from DetailDispatch d
           where d.status = :status
             and d.estimatedArrivalDate <= :now
           order by d.estimatedArrivalDate
           """)
    List<Long> findIdsDueForDelivery(@Param("status") DispatchStatus status,
                                     @Param("now") LocalDateTime now,
                                     Pageable pageable);

    //@Lock(LockModeType.PESSIMISTIC_WRITE)
    //Optional<DetailDispatch> findById(Long id);

    /** Dashboard */
    long countByStatus(DispatchStatus status);

    List<DetailDispatch> findTop10ByStatusOrderByIdDesc(DispatchStatus status);

    boolean existsByQualityInspection_Id(Long qualityInspectionId);
}
