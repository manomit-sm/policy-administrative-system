package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.ClaimsRequest;
import com.ipas.backend.dto.response.ClaimsResponse;
import com.ipas.backend.dto.response.PolicyDocumentResponse;
import com.ipas.backend.dto.response.PolicyResponse;
import com.ipas.backend.entity.*;
import com.ipas.backend.util.SequenceNumberGenerator;
import com.ipas.backend.util.S3Upload;
import org.mapstruct.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClaimsMapper {

    @Mapping(source = "supportingDocumentList", target = "supportingDocuments")
    @Mapping(target = "benefitTypes", expression = "java(benefit)")
    @Mapping(target = "member", expression = "java(member)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "claimNumber", expression = "java(claimNumberGenerator.generate(\"claim_seq\", \"CLM\"))")
    Claims toClaimsEntity(ClaimsRequest claimsRequest, @Context String userId, List<String> supportingDocumentList, @Context GroupPolicy policy, @Context Member member, @Context Benefit benefit, @Context SequenceNumberGenerator claimNumberGenerator);

    @Mapping(source = "policy", target = "policyResponse")
    @Mapping(source = "member", target = "memberDetailResponse")
    @Mapping(source = "benefitTypes", target = "benefitResponse")
    @Mapping(source = "policy.groups.id", target = "policyResponse.groupId")
    @Mapping(source = "policy.groups.groupName", target = "policyResponse.groupName")
    @Mapping(source = "policy.benefitPackage.id", target = "policyResponse.benefitPackageId")
    @Mapping(source = "policy.benefitPackage.name", target = "policyResponse.benefitPackageName")
    @Mapping(source = "member.policy.policyNumber", target = "memberDetailResponse.policyNumber")
    @Mapping(source = "member.policy.id", target = "memberDetailResponse.policyId")
    @Mapping(source = "member.groups.groupName", target = "memberDetailResponse.groupName")
    @Mapping(source = "member.groups.id", target = "memberDetailResponse.groupId")
    @Mapping(source = "member.benefitPackage.id", target = "memberDetailResponse.benefitPackageId")
    @Mapping(source = "member.benefitPackage.name", target = "memberDetailResponse.benefitPackageName")
    ClaimsResponse toClaimsResponse(Claims claims, @Context S3Upload s3Upload, @Context String userid);


    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "benefitTypes", expression = "java(benefit)")
    @Mapping(target = "member", expression = "java(member)")
    @Mapping(target = "policy", expression = "java(policy)")
    void updateClaimsFromClaimsRequest(ClaimsRequest claimsRequest, @MappingTarget Claims claims, @Context String userId, @Context GroupPolicy policy, @Context Member member, @Context Benefit benefit);


    default long map(Set<Member> members) {
        return members == null ? 0L : members.size();
    }

    @AfterMapping
    default void mapSupportingDocuments(Claims claims,
                                        @MappingTarget ClaimsResponse response,
                                        @Context S3Upload s3Upload,
                                        @Context String userId) {
        if (claims.getSupportingDocuments() != null && !claims.getSupportingDocuments().isEmpty()) {
            List<String> urls = claims.getSupportingDocuments().stream()
                    .map(s3Upload::preSignDownload)
                    .toList();
            response.setSupportingDocuments(urls);
        }

        var policyDetails = response.getPolicyResponse();
        if (policyDetails != null && policyDetails.policyDocuments() != null) {
            var enrichedDocs = policyDetails.policyDocuments().stream()
                    .map(doc -> new PolicyDocumentResponse(
                            doc.id(),
                            doc.fileName(),
                            doc.size(),
                            s3Upload.preSignDownload(doc.fileName())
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
        response.setPolicyResponse(policyDetails);
    }
}
