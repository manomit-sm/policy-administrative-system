package com.ipas.backend.service;

import com.ipas.backend.dto.request.BenefitRequest;
import com.ipas.backend.dto.response.BenefitResponse;

import java.util.List;

public interface BenefitService {

    BenefitResponse create(BenefitRequest benefitRequest);
    BenefitResponse getById(String id);
    List<BenefitResponse> listAll();
    BenefitResponse update(String id, BenefitRequest request);
    void delete(String id);
}
