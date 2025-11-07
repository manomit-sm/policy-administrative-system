package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.CommissionRequest;
import com.ipas.backend.dto.response.AgentResponse;
import com.ipas.backend.dto.response.CommissionResponse;
import com.ipas.backend.dto.response.PolicyDocumentResponse;
import com.ipas.backend.dto.response.PolicyResponse;
import com.ipas.backend.entity.Agent;
import com.ipas.backend.entity.Commission;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.entity.Member;
import com.ipas.backend.util.S3Upload;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CommissionMapper {

    @Mapping(target = "agent", expression = "java(agent)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "userId", expression = "java(userId)")
    Commission toCommissionEntity(CommissionRequest request, @Context String userId, @Context Agent agent, @Context GroupPolicy policy);

    @Mapping(source = "agent", target = "commissionAgent")
    @Mapping(source = "policy", target = "commissionPolicy")
    @Mapping(source = "policy.groups.id", target = "commissionPolicy.groupId")
    @Mapping(source = "policy.groups.groupName", target = "commissionPolicy.groupName")
    @Mapping(source = "policy.benefitPackage.id", target = "commissionPolicy.benefitPackageId")
    @Mapping(source = "policy.benefitPackage.name", target = "commissionPolicy.benefitPackageName")
    CommissionResponse toCommissionResponse(Commission commission, @Context S3Upload s3Upload, @Context String userId);

    default long map(Set<Member> members) {
        return members == null ? 0L : members.size();
    }

    @AfterMapping
    default CommissionResponse agentAndPolicyDocument(Commission commission,
                                 @MappingTarget CommissionResponse commissionResponse,
                                 @Context S3Upload s3Upload, @Context String userId) {
        var agentDetails = commissionResponse.commissionAgent();
        if (agentDetails != null && agentDetails.photo() != null) {
            agentDetails = new CommissionResponse.CommissionAgent(
                    agentDetails.id(),
                    agentDetails.firstName(),
                    agentDetails.lastName(),
                    agentDetails.contactNumber(),
                    agentDetails.email(),
                    agentDetails.commissionStructure(),
                    agentDetails.idNumber(),
                    s3Upload.preSignDownload(agentDetails.photo())
            );
        }

        var policyDetails = commissionResponse.commissionPolicy();
        if (policyDetails != null && policyDetails.policyDocuments() != null) {
            var enrichedDocs = policyDetails.policyDocuments().stream()
                    .map(doc -> new PolicyDocumentResponse(
                            doc.id(),
                            doc.fileName(),
                            doc.size(),
                            s3Upload.preSignDownload( doc.fileName())
                    )).collect(Collectors.toSet());

            policyDetails = new PolicyResponse(
                    policyDetails.id(),
                    policyDetails.groupName(),
                    policyDetails.policyNumber(),
                    policyDetails.startDate(),
                    policyDetails.endDate(),
                    policyDetails.members(),
                    policyDetails.status(),
                    policyDetails.groupId(),
                    policyDetails.benefitPackageId(),
                    policyDetails.benefitPackageName(),
                    policyDetails.type(),
                    enrichedDocs
            );
        }

        return new CommissionResponse(
                commissionResponse.id(),
                commissionResponse.amount(),
                commissionResponse.commissionDate(),
                agentDetails,
                policyDetails
        );
    }

}
