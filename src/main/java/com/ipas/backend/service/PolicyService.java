package com.ipas.backend.service;

import com.ipas.backend.dto.request.PolicyRequest;
import com.ipas.backend.dto.request.UpdatePolicyRequest;
import com.ipas.backend.dto.response.MemberDetailResponse;
import com.ipas.backend.dto.response.PolicyDetails;
import com.ipas.backend.dto.response.PolicyDocumentDetails;
import com.ipas.backend.dto.response.PolicyResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PolicyService {

    PolicyResponse create(PolicyRequest policyRequest, List<MultipartFile> files);

    List<PolicyResponse> list();

    List<PolicyDocumentDetails> listDocuments();

    List<PolicyDocumentDetails> getDocumentsById(String id);

    PolicyDetails find(String id);

    String deleteDocument(String policyId, String policyDocumentId);

    PolicyResponse update(UpdatePolicyRequest updatePolicyRequest, List<MultipartFile> files);

    List<MemberDetailResponse> getMembersListByPolicyId(String policyId);
}
