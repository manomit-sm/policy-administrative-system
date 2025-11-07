package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.GroupRequest;
import com.ipas.backend.dto.response.GroupResponse;
import com.ipas.backend.entity.Groups;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GroupMapper {

    @Mapping(source = "groupPolicies", target = "policies")
    GroupResponse toGroupResponse(Groups groups);

    Groups toGroupEntity(GroupRequest groupRequest, @Context String userid);

    void updateGroupsFromGroupRequest(GroupRequest groupRequest, @MappingTarget Groups groups, @Context String userid);

    @AfterMapping
    default void setUserId(@MappingTarget Groups groups, @Context String userId) {
        groups.setUserId(userId);
    }
}
