package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.GroupRequest;
import com.ipas.backend.dto.response.GroupResponse;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.entity.Groups;
import com.ipas.backend.mapper.GroupMapper;
import com.ipas.backend.repository.GroupRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.service.GroupService;
import com.ipas.backend.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupServiceImplementation implements GroupService {

    private final GroupRepository repository;
    private final CurrentUserProvider currentUserProvider;
    private final GroupMapper groupMapper;
    private final PolicyRepository policyRepository;

    @Override
    public GroupResponse create(GroupRequest groupRequest) {
        var group = groupMapper.toGroupEntity(groupRequest, currentUserProvider.getUserId());
        var savedGroup = repository.save(group);
        return groupMapper.toGroupResponse(savedGroup);
    }

    @Override
    public GroupResponse getById(String id) {
        Groups groups = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + id));
        return groupMapper.toGroupResponse(groups);
    }

    @Override
    public List<GroupResponse> listAll() {
        return repository.findAllGroupByUser(currentUserProvider.getUserId()).stream().map(groupMapper::toGroupResponse).toList();
    }

    @Override
    @Transactional
    public GroupResponse update(String id, GroupRequest groupRequest) {
        Groups groups = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + id));
        groupMapper.updateGroupsFromGroupRequest(groupRequest, groups, currentUserProvider.getUserId());
        var updatedGroups = repository.save(groups);
        return groupMapper.toGroupResponse(updatedGroups);
    }

    @Override
    public void delete(String id) {
        var uuid = getUuidIfExists(id);
        repository.deleteById(uuid);
    }

    @Override
    public Map<String, String> getPoliciesByGroupId(String groupId) {
        var uuid = getUuidIfExists(groupId);
        return policyRepository
                .findByUserIdAndGroups_Id(currentUserProvider.getUserId(), uuid)
                .stream()
                .collect(
                        Collectors.toConcurrentMap(
                                policy -> policy.getId().toString(),
                                GroupPolicy::getPolicyNumber
                        )
                );
    }

    private UUID getUuidIfExists(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Group not found: " + id);
        }
        return uuid;
    }
}
