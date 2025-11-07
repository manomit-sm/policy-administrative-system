package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.event.PolicyDocumentDeletedEvent;
import com.ipas.backend.dto.request.PolicyRequest;
import com.ipas.backend.dto.request.UpdatePolicyRequest;
import com.ipas.backend.dto.response.*;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.entity.PolicyDocuments;
import com.ipas.backend.exception.PolicyNotFoundException;
import com.ipas.backend.mapper.MapperIPas;
import com.ipas.backend.mapper.PolicyMapper;
import com.ipas.backend.repository.BenefitPackageRepository;
import com.ipas.backend.repository.GroupRepository;
import com.ipas.backend.repository.PolicyDocumentRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.service.PolicyService;
import com.ipas.backend.util.CurrentUserProvider;
import com.ipas.backend.util.S3Upload;
import com.ipas.backend.util.SequenceNumberGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PolicyServiceImplementation implements PolicyService {

    private final PolicyRepository policyRepository;
    private final ExecutorService fileExecutor = Executors.newFixedThreadPool(3);
    private final S3Upload s3Upload;
    private final PolicyMapper policyMapper;
    private final CurrentUserProvider currentUserProvider;
    private final MapperIPas mapperIPas;
    private final PolicyDocumentRepository policyDocumentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final GroupRepository groupRepository;
    private final BenefitPackageRepository benefitPackageRepository;
    private final SequenceNumberGenerator sequenceNumberGenerator;

    @Override
    @Transactional
    public PolicyResponse create(PolicyRequest policyRequest, List<MultipartFile> files) {
        var cognitoUserId = currentUserProvider.getUserId();

        var group = groupRepository.findByIdAndUserId(UUID.fromString(policyRequest.groupId()), cognitoUserId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found for the id " + policyRequest.groupId()));

        var benefitPackage = benefitPackageRepository.findByIdAndUserId(UUID.fromString(policyRequest.benefitPackageId()), cognitoUserId)
                .orElseThrow(() -> new IllegalArgumentException("Benefit Package not found for the id " + policyRequest.benefitPackageId()));

        var policyDocumentUploadResponseList = files.stream()
                .map(s3Upload::futureFileUpload)
                .toList();
        // 2️⃣ Register a rollback callback to clean up uploaded files if transaction fails
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        policyDocumentUploadResponseList.forEach(policyDocumentUploadResponse -> fileExecutor.submit(() -> {
                            try {
                                s3Upload.deleteFile(policyDocumentUploadResponse.fileName());
                            } catch (Exception e) {
                                log.error("Failed to delete S3 file asynchronously: {}", policyDocumentUploadResponse.fileName(), e);
                            }
                        }));
                    }
                }
            });
        }

        GroupPolicy groupPolicy = policyMapper.toPolicyEntity(policyRequest, currentUserProvider.getUserId(), group, benefitPackage, sequenceNumberGenerator);
        Set<PolicyDocuments> policyDocuments = policyMapper.toEntityPolicyDocuments(policyDocumentUploadResponseList, cognitoUserId);
        groupPolicy.addPolicyDocuments(policyDocuments);
        GroupPolicy savedGroupPolicy = policyRepository.save(groupPolicy);
        return policyMapper.toDto(savedGroupPolicy,cognitoUserId, s3Upload);
    }

    @Override
    @Transactional
    public PolicyResponse update(UpdatePolicyRequest updatePolicyRequest, List<MultipartFile> files) {

        GroupPolicy existingGroupPolicy = policyRepository.findById(UUID.fromString(updatePolicyRequest.policyId()))
                .orElseThrow(() -> new EntityNotFoundException("Policy ID not found"));

        var cognitoUserId = currentUserProvider.getUserId();

        List<PolicyDocumentUploadResponse> policyDocumentUploadResponseList = List.of();

        // ✅ Only process files if not null and not empty
        if (files != null && !files.isEmpty()) {
            policyDocumentUploadResponseList = files.stream()
                    .map(s3Upload::futureFileUpload)
                    .toList();


            Set<PolicyDocuments> newDocuments = policyMapper.toEntityPolicyDocuments(policyDocumentUploadResponseList, cognitoUserId);
            newDocuments.forEach(doc -> {
                doc.setPolicy(existingGroupPolicy);
                existingGroupPolicy.addPolicyDocument(doc);
            });

            // ✅ Register rollback cleanup *only if we uploaded files*
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                List<PolicyDocumentUploadResponse> uploadedDocs = policyDocumentUploadResponseList; // effectively final
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) {
                            uploadedDocs.forEach(doc ->
                                    fileExecutor.submit(() -> {
                                        try {
                                            s3Upload.deleteFile(doc.fileName());
                                        } catch (Exception e) {
                                            log.error("Failed to delete S3 file asynchronously: {}", doc.fileName(), e);
                                        }
                                    })
                            );
                        }
                    }
                });
            }
        }

        // ✅ Update non-document fields from request
        policyMapper.updatePolicyFromRequest(updatePolicyRequest, existingGroupPolicy);

        GroupPolicy updatedGroupPolicy = policyRepository.save(existingGroupPolicy);

        return policyMapper.toDto(updatedGroupPolicy, cognitoUserId, s3Upload);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberDetailResponse> getMembersListByPolicyId(String policyId) {
        GroupPolicy existingGroupPolicy = policyRepository.findByIdAndUserId(UUID.fromString(policyId), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy ID not found"));
        return existingGroupPolicy.getMembers()
                .stream()
                .map(policyMapper::toMemberResponseDetails)
                .toList();
    }


    @Override
    public List<PolicyResponse> list() {
        return policyRepository
                .findPolicyWithMembersCount(currentUserProvider.getUserId())
                .stream()
                .map(policy -> policyMapper.toDto(policy, currentUserProvider.getUserId(), s3Upload)).toList();
    }

    @Override
    public List<PolicyDocumentDetails> listDocuments() {
        var cognitoUserId = currentUserProvider.getUserId();
        List<GroupPolicy> allWithDocuments = policyRepository.findAllWithDocuments(cognitoUserId);
        return allWithDocuments.stream()
            .flatMap(policy ->
                    policy.getPolicyDocuments().stream()
                            .map(policyDocument -> getPolicyDocumentDetails(policyDocument, cognitoUserId))
            ).sorted(Comparator.comparing(PolicyDocumentDetails::policyNumber)).toList();
    }

    @Override
    public List<PolicyDocumentDetails> getDocumentsById(String id) {
        var cognitoUserId = currentUserProvider.getUserId();
        GroupPolicy groupPolicy = policyRepository
                .findByIdAndUserId(UUID.fromString(id), cognitoUserId)
                .orElseThrow(() -> new PolicyNotFoundException("Policy Id not found for logged-in user"));

        return groupPolicy.getPolicyDocuments()
                .stream()
                .map(policyDocuments -> getPolicyDocumentDetails(policyDocuments, cognitoUserId))
                .toList();
    }

    @Override
    public PolicyDetails find(String id) {
        var cognitoUserId = currentUserProvider.getUserId();
        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(id), cognitoUserId)
                .orElseThrow(() -> new PolicyNotFoundException("Policy Id not found for logged-in user"));
        return policyMapper.toPolicyDetails(policy, cognitoUserId, s3Upload);
    }

    @Override
    @Transactional
    public String deleteDocument(String policyId, String policyDocumentId) {
        PolicyDocuments policyDocuments = policyDocumentRepository
                .findByIdAndPolicyId(UUID.fromString(policyDocumentId), UUID.fromString(policyId))
                .orElseThrow(() -> new EntityNotFoundException("Policy ID or Policy Document ID not Found"));
        policyDocumentRepository.delete(policyDocuments);
        eventPublisher.publishEvent(
                new PolicyDocumentDeletedEvent(policyDocuments.getFileName(), currentUserProvider.getUserId())
        );
        return "PolicyDocument Deleted successfully";
    }

    private PolicyDocumentDetails getPolicyDocumentDetails(PolicyDocuments policyDocument, String cognitoUserId) {
        String signDownloadFile = s3Upload.preSignDownload(cognitoUserId + "/" + policyDocument.getFileName());
        return mapperIPas.toPolicyDocuments(policyDocument, signDownloadFile);
    }
}
