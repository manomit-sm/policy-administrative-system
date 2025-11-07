package com.ipas.backend.mapper;


import com.ipas.backend.dto.response.BenefitPackageResponse;
import com.ipas.backend.entity.BenefitPackage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BenefitPackageMapper {

    @Mapping(source = "productTypes.id", target = "productTypeId")
    @Mapping(source = "productTypes.name", target = "productTypeName")
    @Mapping(source = "benefit.id", target = "benefitId")
    @Mapping(source = "benefit.name", target = "benefitName")
    BenefitPackageResponse toBenefitPackageResponse(BenefitPackage benefitPackage);
}
