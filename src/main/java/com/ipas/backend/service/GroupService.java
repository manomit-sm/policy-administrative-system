package com.ipas.backend.service;

import com.ipas.backend.dto.request.GroupRequest;
import com.ipas.backend.dto.response.GroupResponse;

import java.util.List;
import java.util.Map;

public interface GroupService {

    GroupResponse create(GroupRequest groupRequest);
    GroupResponse getById(String id);
    List<GroupResponse> listAll();
    GroupResponse update(String id, GroupRequest groupRequest);
    void delete(String id);

    Map<String, String> getPoliciesByGroupId(String groupId);
}
