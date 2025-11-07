package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.ReceiptRequest;
import com.ipas.backend.dto.response.ReceiptResponse;
import com.ipas.backend.entity.Receipt;
import com.ipas.backend.mapper.ReceiptMapper;
import com.ipas.backend.repository.InvoiceRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.repository.ReceiptRepository;
import com.ipas.backend.service.ReceiptService;
import com.ipas.backend.util.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReceiptServiceImplementation implements ReceiptService {

    private final ReceiptRepository repository;
    private final InvoiceRepository invoiceRepository;
    private final PolicyRepository policyRepository;
    private final ReceiptMapper mapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional
    public ReceiptResponse create(ReceiptRequest receiptRequest) {
        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(receiptRequest.policyId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found"));
        var invoice = invoiceRepository.findByIdAndUserId(UUID.fromString(receiptRequest.invoiceId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found for the ID = " + receiptRequest.invoiceId()));

        Receipt receipt = mapper.toReceiptEntity(receiptRequest, currentUserProvider.getUserId(), policy, invoice);
        var savedReceipt = repository.save(receipt);
        return mapper.toReceiptResponse(savedReceipt);
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptResponse getById(String id) {
        var receipt = repository
                .findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Receipt not found"));
        return mapper.toReceiptResponse(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiptResponse> listAll() {
        return repository.findByUserId(currentUserProvider.getUserId())
                .stream()
                .map(mapper::toReceiptResponse)
                .toList();
    }

    @Override
    public ReceiptResponse update(String id, ReceiptRequest receiptRequest) {
        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(receiptRequest.policyId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found"));
        var invoice = invoiceRepository.findByIdAndUserId(UUID.fromString(receiptRequest.invoiceId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found for the ID = " + receiptRequest.invoiceId()));
        var receipt = repository
                .findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Receipt not found"));
        mapper.updateReceiptMapper(receiptRequest, receipt, currentUserProvider.getUserId(), policy, invoice);
        var updatedReceipt = repository.save(receipt);
        return mapper.toReceiptResponse(updatedReceipt);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Receipt details Not Found: " + id);
        }
        repository.deleteById(uuid);
    }
}
