package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.MemberRequest;
import com.ipas.backend.dto.request.MemberDependent;
import com.ipas.backend.dto.request.PolicyRequest;
import com.ipas.backend.dto.request.UpdatePolicyRequest;
import com.ipas.backend.dto.response.*;
import com.ipas.backend.entity.*;
import com.ipas.backend.util.S3Upload;
import com.ipas.backend.util.SequenceNumberGenerator;
import org.mapstruct.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PolicyMapper {


    @Mapping(target = "policyNumber", expression = "java(policyNumberGenerator.generate(\"policy_seq\", \"POLICY\"))")
    GroupPolicy toPolicyEntity(PolicyRequest policyRequest, @Context String userid, @Context Groups groups, @Context BenefitPackage benefitPackage, @Context SequenceNumberGenerator policyNumberGenerator);

    @Mapping(target = "dependents", ignore = true)
    Member toMemberEntity(MemberRequest memberRequest, @Context String userId, @Context GroupPolicy groupPolicy, @Context Groups groups, @Context BenefitPackage benefitPackage);


    @Mapping(target = "members", expression = "java(policy.getMembers() != null ? policy.getMembers().size() : 0)")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "endDate", source = "endDate")
    @Mapping(target = "groupId", source = "groups.id")
    @Mapping(target = "groupName", source = "groups.groupName")
    @Mapping(target = "benefitPackageId", source = "benefitPackage.id")
    @Mapping(target = "benefitPackageName", source = "benefitPackage.name")
    @Mapping(target = "policyDocuments", source = "policyDocuments")
    @Mapping(target = "policyDocuments.fileUrl", expression = "java(generateFileUrl(doc.getFileName(), currentUserId, s3Upload))")
    PolicyResponse toDto(GroupPolicy policy, @Context String currentUserId, @Context S3Upload s3Upload);

    @Mapping(target = "policyDocuments", source = "policyDocuments")
    @Mapping(target = "groupId", source = "groups.id")
    @Mapping(target = "groupName", source = "groups.groupName")
    @Mapping(target = "benefitPackageId", source = "benefitPackage.id")
    @Mapping(target = "benefitPackageName", source = "benefitPackage.name")
    PolicyDetails toPolicyDetails(GroupPolicy groupPolicy, @Context String currentUserId, @Context S3Upload s3Upload);

    @Mapping(target = "fileUrl", expression = "java(generateFileUrl(doc.getFileName(), currentUserId, s3Upload))")
    PolicyDocumentResponse toPolicyDetails(PolicyDocuments doc, @Context String currentUserId, @Context S3Upload s3Upload);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updatePolicyFromRequest(UpdatePolicyRequest updatePolicyRequest, @MappingTarget GroupPolicy groupPolicy);

    Set<PolicyDocuments> toEntityPolicyDocuments(Collection<PolicyDocumentUploadResponse> policyDocumentUploadResponseList, @Context String userId);

    Dependents mapDependent(MemberDependent memberDependent, @Context String userId);

    @Mapping(source = "policy.id", target = "policyId")
    @Mapping(source = "groups.groupName", target = "groupName")
    @Mapping(source = "groups.id", target = "groupId")
    @Mapping(source = "policy.policyNumber", target = "policyNumber")
    @Mapping(source = "benefitPackage.id", target = "benefitPackageId")
    @Mapping(source = "benefitPackage.name", target = "benefitPackageName")
    @Mapping(source = "member.dependents", target = "dependents")
    MemberDetailResponse toMemberResponseDetails(Member member);

    default LocalDate mapStringToLocalDate(String date) {
        if (date == null || date.isBlank()) return null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return LocalDate.parse(date, formatter);
    }

    default String generateFileUrl(String fileName, String currentUserId, S3Upload s3Upload) {
        return s3Upload.preSignDownload(fileName);
    }

    default Member mapWithDependents(MemberRequest memberRequest, @Context String userid, @Context GroupPolicy groupPolicy, @Context Groups groups, @Context BenefitPackage benefitPackage) {
        Member member = toMemberEntity(memberRequest,userid, groupPolicy, groups, benefitPackage);
        if (memberRequest.dependents() != null) {
            List<Dependents> dependents = memberRequest.dependents().stream()
                    .map(memberDependent -> mapDependent(memberDependent, userid))
                    .toList();
            member.addDependents(dependents);
        }
        return member;
    }

    @AfterMapping
    default void setCurrentUser(@MappingTarget GroupPolicy groupPolicy, @Context String userId, @Context Groups groups, @Context BenefitPackage benefitPackage) {
        groupPolicy.setUserId(userId);
        groupPolicy.setGroups(groups);
        groupPolicy.setBenefitPackage(benefitPackage);
    }

    @AfterMapping
    default void setCurrentUser(@MappingTarget Member member, @Context String userId, @Context GroupPolicy groupPolicy, @Context Groups groups, @Context BenefitPackage benefitPackage) {
        member.setUserId(userId);
        member.setPolicy(groupPolicy);
        member.setGroups(groups);
        member.setBenefitPackage(benefitPackage);
    }

    @AfterMapping
    default void setCurrentUser(@MappingTarget PolicyDocuments policyDocuments, @Context String userId) {
        policyDocuments.setUserId(userId);
    }

    @AfterMapping
    default void setCurrentUser(@MappingTarget Dependents dependents, @Context String userId) {
        dependents.setUserId(userId);
    }

    @Mapping(target = "dependents", ignore = true)
    void updateMemberFromMemberRequest(MemberRequest memberRequest, @MappingTarget Member member, @Context String userId, @Context GroupPolicy groupPolicy, @Context Groups groups, @Context BenefitPackage benefitPackage);

    @AfterMapping
    default void handleDependents(MemberRequest memberRequest,
                                  @MappingTarget Member member,
                                  @Context String userId,
                                  @Context GroupPolicy groupPolicy,
                                  @Context Groups groups,
                                  @Context BenefitPackage benefitPackage) {

        Map<UUID, Dependents> existingMap = member.getDependents().stream()
                .collect(Collectors.toMap(Dependents::getId, d -> d));

        Set<UUID> incomingIds = memberRequest.dependents().stream()
                .map(MemberDependent::id)
                .filter(Objects::nonNull)
                .map(UUID::fromString)
                .collect(Collectors.toSet());


        member.removeDependentsNotIn(incomingIds);

        for (MemberDependent dto : memberRequest.dependents()) {
            if (dto.id() != null) {
                UUID depId = UUID.fromString(dto.id());
                Dependents existing = existingMap.get(depId);
                if (existing != null) {
                    existing.setFirstName(dto.firstName());
                    existing.setLastName(dto.lastName());
                    existing.setDob(LocalDate.parse(dto.dob(), DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    existing.setRelationship(dto.relationship());
                    existing.setGender(dto.gender());
                    existing.setUserId(userId);
                    existing.setIdNumber(dto.idNumber());
                }
            } else {
                // New dependent
                Dependents dep = new Dependents();
                dep.setFirstName(dto.firstName());
                dep.setLastName(dto.lastName());
                dep.setDob(LocalDate.parse(dto.dob(), DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                dep.setRelationship(dto.relationship());
                dep.setGender(dto.gender());
                dep.setUserId(userId);
                dep.setIdNumber(dto.idNumber());
                dep.setMember(member);
                member.addDependent(dep);
            }
        }
    }


}
