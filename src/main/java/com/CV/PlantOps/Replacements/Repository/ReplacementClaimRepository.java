package com.CV.PlantOps.Replacements.Repository;

import com.CV.PlantOps.Replacements.Entity.ReplacementClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReplacementClaimRepository extends JpaRepository<ReplacementClaim, Long> {
    @Query("""
        SELECT CASE WHEN COUNT(rc) > 0 THEN TRUE ELSE FALSE END
        FROM ReplacementClaim rc
        WHERE rc.dispatch.qualityInspection.id = :qualityInspectionId
    """)
    boolean existsByQualityInspectionId(@Param("qualityInspectionId") Long qualityInspectionId);

    @Query("""
        SELECT rc
        FROM ReplacementClaim rc
        JOIN rc.dispatch dd
        WHERE dd.qualityInspection.id = :qualityInspectionId
    """)
    ReplacementClaim findByDetailDispatchQualityInspectionId(@Param("qualityInspectionId") Long qualityInspectionId);

    Optional<ReplacementClaim> findByDispatch_Id(Long detailDispatchId);
}
