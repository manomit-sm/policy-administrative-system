package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.MemberDependent;
import com.ipas.backend.dto.request.MemberRequest;
import com.ipas.backend.dto.response.MemberDetailResponse;
import com.ipas.backend.entity.*;
import com.ipas.backend.mapper.PolicyMapper;
import com.ipas.backend.repository.MemberRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.service.MemberService;
import com.ipas.backend.util.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class MemberServiceImplementation implements MemberService {

    private final MemberRepository memberRepository;
    private final PolicyRepository policyRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PolicyMapper policyMapper;

    @Override
    @Transactional
    public MemberDetailResponse create(MemberRequest memberRequest) {
        var currentUser = currentUserProvider.getUserId();
        GroupPolicy groupPolicy = policyRepository.findByIdAndUserId(
                UUID.fromString(memberRequest.policyId()),
                currentUser
        )
                .orElseThrow(() -> new EntityNotFoundException("Policy ID not found"));
        Groups groups = groupPolicy.getGroups();
        BenefitPackage benefitPackage = groupPolicy.getBenefitPackage();
        Member member = policyMapper.mapWithDependents(memberRequest, currentUser, groupPolicy, groups, benefitPackage);
        var savedMember = memberRepository.save(member);
        return policyMapper.toMemberResponseDetails(savedMember);
    }

    @Override
    @Transactional
    public MemberDetailResponse update(MemberRequest memberRequest) {
        var currentUser = currentUserProvider.getUserId();
        Member member = memberRepository.findByIdAndUserId(UUID.fromString(memberRequest.id()), currentUser)
                .orElseThrow(() -> new EntityNotFoundException("Member Not Found"));
        GroupPolicy groupPolicy = policyRepository.findByIdAndUserId(
                        UUID.fromString(memberRequest.policyId()),
                        currentUser
                )
                .orElseThrow(() -> new EntityNotFoundException("Policy ID not found"));
        Groups groups = groupPolicy.getGroups();
        BenefitPackage benefitPackage = groupPolicy.getBenefitPackage();
        policyMapper.updateMemberFromMemberRequest(memberRequest, member, currentUser, groupPolicy, groups, benefitPackage);
        var updatedMember = memberRepository.save(member);
        return policyMapper.toMemberResponseDetails(updatedMember);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberDetailResponse> list() {
        return memberRepository.findAllMemberByUser(currentUserProvider.getUserId()).stream().map(policyMapper::toMemberResponseDetails).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDetailResponse getById(String id) {
        Member member = memberRepository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Member Not Found"));
        return policyMapper.toMemberResponseDetails(member);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!memberRepository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new EntityNotFoundException("Member not found: " + id);
        }
        memberRepository.deleteById(uuid);
    }


}
