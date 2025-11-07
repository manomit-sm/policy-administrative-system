package com.ipas.backend.service;


import com.ipas.backend.dto.request.InvoiceRequest;
import com.ipas.backend.dto.response.InvoiceResponse;

import java.util.List;

public interface InvoiceService {

    InvoiceResponse create(InvoiceRequest invoiceRequest);
    InvoiceResponse getById(String id);
    List<InvoiceResponse> listAll();
    InvoiceResponse update(String id, InvoiceRequest invoiceRequest);
    void delete(String id);
}
