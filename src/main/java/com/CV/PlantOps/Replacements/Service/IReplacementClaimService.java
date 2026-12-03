package com.CV.PlantOps.Replacements.Service;

import com.CV.PlantOps.Replacements.Dto.ReplacementClaimRequest;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimResponse;
import com.CV.PlantOps.Replacements.Dto.ReplacementClaimUpdateRequest;

import java.util.List;

public interface IReplacementClaimService {

    ReplacementClaimResponse create(ReplacementClaimRequest request);

    List<ReplacementClaimResponse> findAll();

    ReplacementClaimResponse update(Long id, ReplacementClaimUpdateRequest request);

    void delete(Long id);
}
