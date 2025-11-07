package com.ipas.backend.service;


import com.ipas.backend.dto.request.ClaimsRequest;
import com.ipas.backend.dto.response.ClaimsResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClaimService {

    ClaimsResponse create(ClaimsRequest claimsRequest, List<MultipartFile> supportingDocuments);
    ClaimsResponse getById(String id);
    List<ClaimsResponse> listAll();
    ClaimsResponse update(String id, ClaimsRequest claimsRequest, List<MultipartFile> supportingDocuments);
    void delete(String id);
    ClaimsResponse updateStatus(String id, String claimStatus);
    ClaimsResponse uploadSupportingDocument(String id, List<MultipartFile> supportingDocuments);
}
