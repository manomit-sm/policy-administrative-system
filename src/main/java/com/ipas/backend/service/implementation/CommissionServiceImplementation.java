package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.CommissionRequest;
import com.ipas.backend.dto.response.CommissionResponse;
import com.ipas.backend.entity.Agent;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.mapper.CommissionMapper;
import com.ipas.backend.repository.AgentRepository;
import com.ipas.backend.repository.CommissionRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.service.CommissionService;
import com.ipas.backend.util.CurrentUserProvider;
import com.ipas.backend.util.S3Upload;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommissionServiceImplementation implements CommissionService {

    private final CurrentUserProvider currentUserProvider;
    private final CommissionRepository commissionRepository;
    private final CommissionMapper commissionMapper;
    private final AgentRepository agentRepository;
    private final PolicyRepository policyRepository;
    private final S3Upload s3Upload;

    @Override
    @Transactional
    public CommissionResponse create(CommissionRequest commissionRequest) {
        var agent = agentRepository.findByIdAndUserId(
                UUID.fromString(commissionRequest.agentId()),
                currentUserProvider.getUserId()
        ).orElseThrow(() -> new EntityNotFoundException("Agent not found"));

        var policy = policyRepository.findByIdAndUserId(
                UUID.fromString(commissionRequest.policyId()),
                currentUserProvider.getUserId()
        ).orElseThrow(() -> new EntityNotFoundException("Policy not found"));

        if (!agent.getPolicies().contains(policy)) {
            agent.getPolicies().add(policy);
            policy.getAgents().add(agent);
        }
        var commission = commissionMapper.toCommissionEntity(commissionRequest, currentUserProvider.getUserId(), agent, policy);
        var savedCommission = commissionRepository.save(commission);
        return commissionMapper.toCommissionResponse(savedCommission, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public CommissionResponse getById(String id) {
        var commissionDetails = commissionRepository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Commission details not found"));
        return commissionMapper.toCommissionResponse(commissionDetails, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommissionResponse> list() {
        return commissionRepository
                .findByUserId(currentUserProvider.getUserId())
                .stream()
                .map(commission -> commissionMapper.toCommissionResponse(commission, s3Upload, currentUserProvider.getUserId()))
                .toList();
    }

    @Override
    @Transactional
    public CommissionResponse update(String commissionId, CommissionRequest commissionRequest) {

        var commission = commissionRepository.findByIdAndUserId(UUID.fromString(commissionId), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Commission details not found"));

        commission.setAmount(commissionRequest.amount());
        commission.setCommissionDate(commissionRequest.commissionDate());

        // If agent/policy change is requested
        if (!commission.getAgent().getId().toString().equalsIgnoreCase(commissionRequest.agentId())) {
            var agent = agentRepository.findByIdAndUserId(
                    UUID.fromString(commissionRequest.agentId()),
                    currentUserProvider.getUserId()
            ).orElseThrow(() -> new EntityNotFoundException("Agent not found"));

            GroupPolicy existingPolicy = commission.getPolicy(); // keep existing policy
            // maintain join table
            if (!agent.getPolicies().contains(existingPolicy)) {
                agent.getPolicies().add(existingPolicy);
                existingPolicy.getAgents().add(agent);
            }

            commission.setAgent(agent);
        }

        if (!commission.getPolicy().getId().toString().equalsIgnoreCase(commissionRequest.policyId())) {
            var policy = policyRepository.findByIdAndUserId(
                    UUID.fromString(commissionRequest.policyId()),
                    currentUserProvider.getUserId()
            ).orElseThrow(() -> new EntityNotFoundException("Policy not found"));

            Agent existingAgent = commission.getAgent(); // keep existing agent
            // maintain join table
            if (!existingAgent.getPolicies().contains(policy)) {
                existingAgent.getPolicies().add(policy);
                policy.getAgents().add(existingAgent);
            }

            commission.setPolicy(policy);
        }
        var updatedCommission = commissionRepository.save(commission);
        return commissionMapper.toCommissionResponse(updatedCommission, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    public void delete(String id) {
        var commission = commissionRepository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Commission details not found"));

        Agent agent = commission.getAgent();
        GroupPolicy policy = commission.getPolicy();

        // 1️⃣ Delete the commission itself
        commissionRepository.delete(commission);

        // 2️⃣ Clean up join table if no more commissions exist between this agent and policy
        boolean hasOther = commissionRepository.existsByAgentAndPolicy(agent, policy);

        if (!hasOther) {
            agent.getPolicies().remove(policy);
            policy.getAgents().remove(agent);
        }
    }
}
