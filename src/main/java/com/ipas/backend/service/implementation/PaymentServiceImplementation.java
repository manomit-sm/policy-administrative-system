package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.PaymentRequest;
import com.ipas.backend.dto.response.PaymentResponse;
import com.ipas.backend.mapper.PaymentMapper;
import com.ipas.backend.repository.ClaimsRepository;
import com.ipas.backend.repository.PaymentRepository;
import com.ipas.backend.service.PaymentService;
import com.ipas.backend.util.CurrentUserProvider;
import com.ipas.backend.util.S3Upload;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImplementation implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PaymentMapper paymentMapper;
    private final ClaimsRepository claimsRepository;
    private final S3Upload s3Upload;

    @Override
    @Transactional
    public PaymentResponse create(PaymentRequest paymentRequest) {
        var claim = claimsRepository
                .findByIdAndUserId(
                        UUID.fromString(paymentRequest.claimId()),
                        currentUserProvider.getUserId()
                ).orElseThrow(() -> new EntityNotFoundException("Claim not found"));
        var payment = paymentMapper.toPaymentEntity(paymentRequest, currentUserProvider.getUserId(), claim);
        var savedPayment = paymentRepository.save(payment);
        return paymentMapper.toPaymentResponse(savedPayment, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getById(String id) {
        var payment = paymentRepository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Payment details not found"));
        return paymentMapper.toPaymentResponse(payment, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> listAll() {
        return paymentRepository.findByUserId(currentUserProvider.getUserId())
                .stream().map(payments -> paymentMapper.toPaymentResponse(payments, s3Upload, currentUserProvider.getUserId()))
                .toList();
    }

    @Override
    @Transactional
    public PaymentResponse update(String id, PaymentRequest paymentRequest) {
        var payment = paymentRepository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Payment details not found"));
        var claim = claimsRepository
                .findByIdAndUserId(
                        UUID.fromString(paymentRequest.claimId()),
                        currentUserProvider.getUserId()
                ).orElseThrow(() -> new EntityNotFoundException("Claim not found"));
        paymentMapper.updatePaymentFromPaymentRequest(paymentRequest, payment, currentUserProvider.getUserId(), claim);
        var updatedPayment = paymentRepository.save(payment);
        return paymentMapper.toPaymentResponse(updatedPayment, s3Upload, currentUserProvider.getUserId());
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!paymentRepository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Payment details Not Found: " + id);
        }
        paymentRepository.deleteById(uuid);
    }

    @Override
    public PaymentResponse updateStatus(String id, String status) {
        var payment = paymentRepository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Payment details not found"));
        payment.setStatus(status);
        var updatedPayment = paymentRepository.save(payment);
        return paymentMapper.toPaymentResponse(updatedPayment, s3Upload, currentUserProvider.getUserId());
    }
}
