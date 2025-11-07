package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.RefundRequest;
import com.ipas.backend.dto.response.RefundResponse;
import com.ipas.backend.entity.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RefundMapper {

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "member", expression = "java(member)")
    @Mapping(target = "receipt", expression = "java(receipt)")
    Refund toRefundEntity(RefundRequest refundRequest, String userId, @Context GroupPolicy policy, @Context Member member, @Context Receipt receipt);

    @Mapping(target = "receiptId", source = "refund.receipt.id")
    @Mapping(target = "firstName", source = "refund.member.firstName")
    @Mapping(target = "lastName", source = "refund.member.lastName")
    @Mapping(target = "memberId", source = "refund.member.id")
    @Mapping(target = "policyId", source = "refund.policy.id")
    @Mapping(target = "policyNumber", source = "refund.policy.policyNumber")
    RefundResponse toRefundResponse(Refund refund);

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "member", expression = "java(member)")
    @Mapping(target = "receipt", expression = "java(receipt)")
    void updateRefundMapper(RefundRequest refundRequest, @MappingTarget Refund refund, String userId, @Context GroupPolicy policy, @Context Member member, @Context Receipt receipt);

}
