package com.CV.PlantOps.Replacements.Mapper;

import com.CV.PlantOps.Replacements.Dto.ReplacementClaimResponse;
import com.CV.PlantOps.Replacements.Entity.ReplacementClaim;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReplacementClaimMapper {

    @Mapping(target = "dispatchCode", source = "dispatch.dispatchCode")
    @Mapping(target = "locationName", source = "warehouse.name")
    @Mapping(target = "authorizationDate", source = "authorizationDate")
    ReplacementClaimResponse toResponse(ReplacementClaim claim);
}
