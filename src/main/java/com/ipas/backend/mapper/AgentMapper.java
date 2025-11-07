package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.AgentRequest;
import com.ipas.backend.dto.response.AgentResponse;
import com.ipas.backend.entity.Agent;
import com.ipas.backend.entity.Member;
import org.mapstruct.*;

import java.util.Set;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AgentMapper {

    @Mapping(target = "photo", source = "photoFileName")
    Agent toAgentEntity(AgentRequest agentRequest, String userId, String photoFileName);

    @Mapping(source = "agent.commissions", target = "commissionResponses")
    @Mapping(source = "agent.policies", target = "policyResponses")
    @Mapping(source = "photoUrl", target = "photo")
    AgentResponse toAgentResponse(Agent agent, String photoUrl);

    @Mapping(target = "photo", source = "photoFileName")
    @Mapping(target = "userId", source = "userId")
    void updateAgentFromAgentRequest(AgentRequest agentRequest, @MappingTarget Agent agent, String userId, String photoFileName);

    @AfterMapping
    default void setUserIdAndPhotoUrl(@MappingTarget Agent agent, String userId, String photoFileName) {
        agent.setUserId(userId);
        agent.setPhoto(photoFileName);
    }

    default long map(Set<Member> members) {
        return members == null ? 0L : members.size();
    }

}
