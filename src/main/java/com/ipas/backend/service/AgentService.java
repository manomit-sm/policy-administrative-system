package com.ipas.backend.service;

import com.ipas.backend.dto.request.AgentRequest;
import com.ipas.backend.dto.response.AgentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AgentService {
    AgentResponse create(AgentRequest agentRequest, MultipartFile photo);
    AgentResponse getById(String id);
    List<AgentResponse> list();
    AgentResponse update(String agentId, AgentRequest agentRequest, MultipartFile photo);
    void delete(String id);
}
