package com.ipas.backend.service;

import com.ipas.backend.dto.request.ProductTypeRequest;
import com.ipas.backend.dto.response.ProductTypeResponse;

import java.util.List;

public interface ProductTypeService {

    ProductTypeResponse create(ProductTypeRequest request);
    ProductTypeResponse getById(String id);
    List<ProductTypeResponse> listAll();
    ProductTypeResponse update(String id, ProductTypeRequest request);
    void delete(String id);
}
