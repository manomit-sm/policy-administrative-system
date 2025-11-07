package com.ipas.backend.service;


import com.ipas.backend.dto.request.RefundRequest;
import com.ipas.backend.dto.response.RefundResponse;

import java.util.List;

public interface RefundService {

    RefundResponse create(RefundRequest refundRequest);
    RefundResponse getById(String id);
    List<RefundResponse> listAll();
    RefundResponse update(String id, RefundRequest refundRequest);
    void delete(String id);
}
