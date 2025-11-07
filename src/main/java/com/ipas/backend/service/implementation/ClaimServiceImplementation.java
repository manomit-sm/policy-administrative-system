package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.ClaimsRequest;
import com.ipas.backend.dto.response.ClaimsResponse;
import com.ipas.backend.entity.Claims;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.mapper.ClaimsMapper;
import com.ipas.backend.repository.BenefitRepository;
import com.ipas.backend.repository.ClaimsRepository;
import com.ipas.backend.repository.MemberRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.service.ClaimService;
import com.ipas.backend.util.SequenceNumberGenerator;
import com.ipas.backend.util.CurrentUserProvider;
import com.ipas.backend.util.S3Upload;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaimServiceImplementation implements ClaimService {

    private final CurrentUserProvider currentUserProvider;
    private final ClaimsRepository repository;
    private final PolicyRepository policyRepository;
    private final BenefitRepository benefitRepository;
    private final MemberRepository memberRepository;
    private final ClaimsMapper claimsMapper;
    private final S3Upload s3Upload;
    private final SequenceNumberGenerator sequenceNumberGenerator;

    @Override
    @Transactional
    public ClaimsResponse create(ClaimsRequest claimsRequest, List<MultipartFile> supportingDocuments) {
        var cognitoUserId = currentUserProvider.getUserId();

        GroupPolicy policy = policyRepository.findByIdAndUserId(UUID.fromString(claimsRequest.policyId()), cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException("Policy Not Found"));

        var member = memberRepository.findByIdAndUserId(UUID.fromString(claimsRequest.memberId()), cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException("Member Not Found"));
        boolean policyMember = memberRepository.existsByIdAndUserIdAndPolicy(UUID.fromString(claimsRequest.memberId()), cognitoUserId, policy);
        if (!policyMember) {
            throw new EntityNotFoundException("Member and Policy not related");
        }
        var benefit = benefitRepository.findByIdAndUserId(UUID.fromString(claimsRequest.benefitTypes()), cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException("Benefit Not Found"));

        List<String> supportingDocumentList = new ArrayList<>();
        if (Objects.nonNull(supportingDocuments) && !supportingDocuments.isEmpty()) {
            supportingDocumentList = supportingDocuments.stream()
                    .map(s3Upload::genericDocumentUpload)
                    .toList();
        }
        Claims newClaims = claimsMapper.toClaimsEntity(claimsRequest, cognitoUserId, supportingDocumentList, policy, member, benefit, sequenceNumberGenerator);
        var savedClaims = repository.save(newClaims);
        return claimsMapper.toClaimsResponse(savedClaims, s3Upload, cognitoUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public ClaimsResponse getById(String id) {
        Claims claims = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Claims Not Found"));
        return claimsMapper.toClaimsResponse(claims, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimsResponse> listAll() {
        return repository.findByUserId(currentUserProvider.getUserId())
                .stream()
                .map(claims -> claimsMapper.toClaimsResponse(claims, s3Upload, currentUserProvider.getUserId()))
                .toList();
    }

    @Override
    @Transactional
    public ClaimsResponse update(String id, ClaimsRequest claimsRequest, List<MultipartFile> supportingDocuments) {
        var cognitoUserId = currentUserProvider.getUserId();
        var policy = policyRepository.findByIdAndUserId(UUID.fromString(claimsRequest.policyId()), cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException("Policy Not Found"));

        var member = memberRepository.findByIdAndUserId(UUID.fromString(claimsRequest.memberId()), cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException("Member Not Found"));

        var benefit = benefitRepository.findByIdAndUserId(UUID.fromString(claimsRequest.benefitTypes()), cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException("Benefit Not Found"));
        boolean policyMember = memberRepository.existsByIdAndUserIdAndPolicy(UUID.fromString(claimsRequest.memberId()), cognitoUserId, policy);
        if (!policyMember) {
            throw new EntityNotFoundException("Member and Policy not related");
        }
        Claims claims = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Claims Not Found"));
        List<String> supportingDocumentList;
        if (Objects.nonNull(supportingDocuments) && !supportingDocuments.isEmpty()) {
            supportingDocumentList = supportingDocuments.stream()
                    .map(s3Upload::genericDocumentUpload)
                    .toList();
        } else {
            supportingDocumentList = claims.getSupportingDocuments();
        }
        claimsMapper.updateClaimsFromClaimsRequest(claimsRequest, claims, cognitoUserId, policy, member, benefit);
        claims.setSupportingDocuments(supportingDocumentList);
        var updatedClaims = repository.save(claims);
        return claimsMapper.toClaimsResponse(updatedClaims, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Claims Not Found: " + id);
        }
        repository.deleteById(uuid);
    }

    @Override
    @Transactional
    public ClaimsResponse updateStatus(String id, String claimStatus) {
        Claims claims = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Claims Not Found"));
        if (!Objects.nonNull(claimStatus) || claimStatus.isEmpty()) {
            throw new IllegalArgumentException("Claim status is required");
        }
        claims.setClaimStatus(claimStatus);
        var updatedClaims = repository.save(claims);
        return claimsMapper.toClaimsResponse(updatedClaims, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    @Transactional
    public ClaimsResponse uploadSupportingDocument(String id, List<MultipartFile> supportingDocuments) {
        Claims claims = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Claims Not Found"));
        List<String> supportingDocumentList = new ArrayList<>();
        if (Objects.nonNull(supportingDocuments) && !supportingDocuments.isEmpty()) {
            var folder = currentUserProvider.getUserId() + "/claims/";
            supportingDocumentList = supportingDocuments.stream()
                    .map(s3Upload::genericDocumentUpload)
                    .toList();
        } else {
            throw new IllegalArgumentException("Supporting Documents areaq!Z required");
        }
        claims.setSupportingDocuments(supportingDocumentList);
        var updatedClaims = repository.save(claims);
        return claimsMapper.toClaimsResponse(updatedClaims, s3Upload, currentUserProvider.getUserId());
    }
}
