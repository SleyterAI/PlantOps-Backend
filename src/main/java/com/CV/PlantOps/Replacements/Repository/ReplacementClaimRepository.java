package com.CV.PlantOps.Replacements.Repository;

import com.CV.PlantOps.Replacements.Entity.ReplacementClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReplacementClaimRepository extends JpaRepository<ReplacementClaim, Long> {
}
