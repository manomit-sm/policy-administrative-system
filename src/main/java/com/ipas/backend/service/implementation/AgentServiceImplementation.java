package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.AgentRequest;
import com.ipas.backend.dto.response.AgentResponse;
import com.ipas.backend.entity.Agent;
import com.ipas.backend.mapper.AgentMapper;
import com.ipas.backend.repository.AgentRepository;
import com.ipas.backend.service.AgentService;
import com.ipas.backend.util.CurrentUserProvider;
import com.ipas.backend.util.S3Upload;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AgentServiceImplementation implements AgentService {

    private final CurrentUserProvider currentUserProvider;
    private final AgentRepository repository;
    private final S3Upload s3Upload;
    private final AgentMapper agentMapper;

    @Override
    @Transactional
    public AgentResponse create(AgentRequest agentRequest, MultipartFile photo) {
        var currentUserId = currentUserProvider.getUserId();
        String photoFileName = s3Upload.genericDocumentUpload(photo);
        Agent newAgent = agentMapper.toAgentEntity(agentRequest, currentUserId, photoFileName);
        Agent savedAgent = repository.save(newAgent);
        return agentMapper.toAgentResponse(savedAgent, s3Upload.preSignDownload(photoFileName));
    }

    @Override
    @Transactional(readOnly = true)
    public AgentResponse getById(String id) {
        var agent = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Agent nto found"));
        return agentMapper.toAgentResponse(agent, s3Upload.preSignDownload(currentUserProvider.getUserId() + "/agent/photo/" + agent.getPhoto()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentResponse> list() {
        return repository.findByUserId(currentUserProvider.getUserId())
                .stream()
                .map(agent -> {
                    var folder = currentUserProvider.getUserId() + "/agent/photo";
                    var photoUrl = s3Upload.preSignDownload(folder + "/" + agent.getPhoto());
                    return agentMapper.toAgentResponse(agent, photoUrl);
                }).toList();
    }

    @Override
    @Transactional
    public AgentResponse update(String agentId, AgentRequest agentRequest, MultipartFile photo) {
        var userId = currentUserProvider.getUserId();
        var agent = repository.findByIdAndUserId(UUID.fromString(agentId), userId)
                .orElseThrow(() -> new EntityNotFoundException("Agent not found"));
        String photoFileName = agent.getPhoto();
        if (Objects.nonNull(photo) && !photo.isEmpty()) {
            photoFileName = s3Upload.genericDocumentUpload(photo);
        }
        agentMapper.updateAgentFromAgentRequest(agentRequest, agent, userId, photoFileName);
        var updatedAgent = repository.save(agent);
        return agentMapper.toAgentResponse(updatedAgent, s3Upload.preSignDownload(photoFileName));
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Agent not found: " + id);
        }
        repository.deleteById(uuid);
    }
}
