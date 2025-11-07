package com.ipas.backend.service;

import com.ipas.backend.dto.request.ReceiptRequest;
import com.ipas.backend.dto.response.ReceiptResponse;

import java.util.List;

public interface ReceiptService {

    ReceiptResponse create(ReceiptRequest receiptRequest);
    ReceiptResponse getById(String id);
    List<ReceiptResponse> listAll();
    ReceiptResponse update(String id, ReceiptRequest receiptRequest);
    void delete(String id);
}
