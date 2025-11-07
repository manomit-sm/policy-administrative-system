package com.ipas.backend.service;


import com.ipas.backend.dto.request.CommissionRequest;
import com.ipas.backend.dto.response.CommissionResponse;

import java.util.List;

public interface CommissionService {
    CommissionResponse create(CommissionRequest commissionRequest);
    CommissionResponse getById(String id);
    List<CommissionResponse> list();
    CommissionResponse update(String commissionId, CommissionRequest commissionRequest);
    void delete(String id);
}
