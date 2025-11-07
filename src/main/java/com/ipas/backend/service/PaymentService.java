package com.ipas.backend.service;


import com.ipas.backend.dto.request.PaymentRequest;
import com.ipas.backend.dto.response.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse create(PaymentRequest paymentRequest);
    PaymentResponse getById(String id);
    List<PaymentResponse> listAll();
    PaymentResponse update(String id, PaymentRequest paymentRequest);
    void delete(String id);

    PaymentResponse updateStatus(String id, String status);
}
