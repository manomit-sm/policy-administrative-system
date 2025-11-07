package com.ipas.backend.service;

import com.ipas.backend.dto.request.MemberRequest;
import com.ipas.backend.dto.response.MemberDetailResponse;

import java.util.List;

public interface MemberService {

    MemberDetailResponse create(MemberRequest memberRequest);
    MemberDetailResponse update(MemberRequest memberRequest);
    List<MemberDetailResponse> list();
    MemberDetailResponse getById(String id);
    void delete(String id);
}
