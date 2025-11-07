package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.ClaimsRequest;
import com.ipas.backend.dto.request.PaymentRequest;
import com.ipas.backend.dto.response.ClaimsResponse;
import com.ipas.backend.dto.response.PaymentResponse;
import com.ipas.backend.dto.response.PolicyDocumentResponse;
import com.ipas.backend.dto.response.PolicyResponse;
import com.ipas.backend.entity.*;
import com.ipas.backend.util.S3Upload;
import org.mapstruct.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PaymentMapper {


    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "claims", expression = "java(claims)")
    Payments toPaymentEntity(PaymentRequest paymentRequest, @Context String userId, @Context Claims claims);


    @Mapping(source = "payment.claims.policy", target = "policyResponse")
    @Mapping(source = "payment.claims.member", target = "memberDetailResponse")
    @Mapping(source = "payment.claims.benefitTypes", target = "benefitResponse")
    @Mapping(source = "payment.claims.policy.groups.id", target = "policyResponse.groupId")
    @Mapping(source = "payment.claims.policy.groups.groupName", target = "policyResponse.groupName")
    @Mapping(source = "payment.claims.policy.startDate", target = "policyResponse.startDate")
    @Mapping(source = "payment.claims.policy.endDate", target = "policyResponse.endDate")
    @Mapping(source = "payment.claims.policy.policyNumber", target = "policyResponse.policyNumber")
    @Mapping(source = "payment.claims.policy.status", target = "policyResponse.status")
    @Mapping(source = "payment.claims.policy.benefitPackage.id", target = "policyResponse.benefitPackageId")
    @Mapping(source = "payment.claims.policy.benefitPackage.name", target = "policyResponse.benefitPackageName")
    @Mapping(source = "payment.claims.member.policy.policyNumber", target = "memberDetailResponse.policyNumber")
    @Mapping(source = "payment.claims.member.policy.id", target = "memberDetailResponse.policyId")
    @Mapping(source = "payment.claims.member.groups.groupName", target = "memberDetailResponse.groupName")
    @Mapping(source = "payment.claims.member.groups.id", target = "memberDetailResponse.groupId")
    @Mapping(source = "payment.claims.member.benefitPackage.id", target = "memberDetailResponse.benefitPackageId")
    @Mapping(source = "payment.claims.member.benefitPackage.name", target = "memberDetailResponse.benefitPackageName")
    @Mapping(source = "payment.claims.member.firstName", target = "memberDetailResponse.firstName")
    @Mapping(source = "payment.claims.member.lastName", target = "memberDetailResponse.lastName")
    @Mapping(source = "claims.claimType", target = "claimType")
    @Mapping(source = "claims.notificationDate", target = "notificationDate")
    @Mapping(source = "claims.incidentDate", target = "incidentDate")
    @Mapping(source = "claims.incidentDescription", target = "incidentDescription")
    @Mapping(source = "claims.diagnosisConditions", target = "diagnosisConditions")
    @Mapping(source = "claims.facilityName", target = "facilityName")
    @Mapping(source = "claims.doctorName", target = "doctorName")
    @Mapping(source = "claims.claimDate", target = "claimDate")
    @Mapping(source = "claims.claimAmount", target = "claimAmount")
    @Mapping(source = "claims.claimStatus", target = "claimStatus")
    @Mapping(source = "claims.treatmentDetails", target = "treatmentDetails")
    @Mapping(source = "claims.id", target = "claimId")
    @Mapping(source = "claims.member.idNumber", target = "memberDetailResponse.idNumber")
    @Mapping(source = "claims.member.dependents", target = "memberDetailResponse.dependents")
    PaymentResponse toPaymentResponse(Payments payment, @Context S3Upload s3Upload, @Context String userid);

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "claims", expression = "java(claims)")
    void updatePaymentFromPaymentRequest(PaymentRequest paymentRequest, @MappingTarget Payments payments, @Context String userId, @Context Claims claims);


    @AfterMapping
    default void mapSupportingDocumentsForClaims(Payments payments,
                                        @MappingTarget PaymentResponse response,
                                        @Context S3Upload s3Upload,
                                        @Context String userId) {
        if (payments.getClaims().getSupportingDocuments() != null && !payments.getClaims().getSupportingDocuments().isEmpty()) {
            List<String> urls = payments.getClaims().getSupportingDocuments().stream()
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
