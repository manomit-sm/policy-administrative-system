package com.ipas.backend.service;

import com.ipas.backend.dto.request.BenefitPackageRequest;
import com.ipas.backend.dto.response.BenefitPackageResponse;

import java.util.List;

public interface BenefitPackageService {

    BenefitPackageResponse create(BenefitPackageRequest benefitPackageRequest);
    BenefitPackageResponse getById(String id);
    List<BenefitPackageResponse> listAll();
    BenefitPackageResponse update(String id, BenefitPackageRequest benefitPackageRequest);
    void delete(String id);
}
