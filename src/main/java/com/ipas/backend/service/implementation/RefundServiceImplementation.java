package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.RefundRequest;
import com.ipas.backend.dto.response.RefundResponse;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.mapper.RefundMapper;
import com.ipas.backend.repository.MemberRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.repository.ReceiptRepository;
import com.ipas.backend.repository.RefundRepository;
import com.ipas.backend.service.RefundService;
import com.ipas.backend.util.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundServiceImplementation implements RefundService {

    private final RefundRepository repository;
    private final MemberRepository memberRepository;
    private final ReceiptRepository receiptRepository;
    private final PolicyRepository policyRepository;
    private final CurrentUserProvider currentUserProvider;
    private final RefundMapper refundMapper;


    @Override
    @Transactional
    public RefundResponse create(RefundRequest refundRequest) {
        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(refundRequest.policyId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found"));
        var receipt = receiptRepository.findByIdAndUserId(UUID.fromString(refundRequest.receiptId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Receipt not found"));

        var member = memberRepository.findByIdAndUserId(UUID.fromString(refundRequest.memberId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Member not found"));

        var newRefund = refundMapper.toRefundEntity(refundRequest, currentUserProvider.getUserId(), policy, member, receipt);
        var savedRefund = repository.save(newRefund);
        return refundMapper.toRefundResponse(savedRefund);
    }

    @Override
    @Transactional(readOnly = true)
    public RefundResponse getById(String id) {
        var refund = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Refund details not found"));
        return refundMapper.toRefundResponse(refund);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundResponse> listAll() {
        return repository.findByUserId(currentUserProvider.getUserId())
                .stream().map(refundMapper::toRefundResponse)
                .toList();
    }

    @Override
    @Transactional
    public RefundResponse update(String id, RefundRequest refundRequest) {
        var refund = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Refund details not found"));

        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(refundRequest.policyId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found"));
        var receipt = receiptRepository.findByIdAndUserId(UUID.fromString(refundRequest.receiptId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Receipt not found"));

        var member = memberRepository.findByIdAndUserId(UUID.fromString(refundRequest.memberId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Member not found"));
        refundMapper.updateRefundMapper(refundRequest, refund, currentUserProvider.getUserId(), policy, member, receipt);
        var updatedRefund = repository.save(refund);
        return refundMapper.toRefundResponse(updatedRefund);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Refund details Not Found: " + id);
        }
        repository.deleteById(uuid);
    }
}
