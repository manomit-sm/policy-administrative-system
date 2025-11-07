package com.ipas.backend.service.implementation;

import com.ipas.backend.dto.request.InvoiceRequest;
import com.ipas.backend.dto.response.InvoiceResponse;
import com.ipas.backend.mapper.InvoiceMapper;
import com.ipas.backend.repository.GroupRepository;
import com.ipas.backend.repository.InvoiceRepository;
import com.ipas.backend.repository.PolicyRepository;
import com.ipas.backend.service.InvoiceService;
import com.ipas.backend.util.CurrentUserProvider;
import com.ipas.backend.util.SequenceNumberGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImplementation implements InvoiceService {

    private final CurrentUserProvider currentUserProvider;
    private final InvoiceRepository repository;
    private final GroupRepository groupRepository;
    private final PolicyRepository policyRepository;
    private final InvoiceMapper invoiceMapper;
    private final SequenceNumberGenerator sequenceNumberGenerator;

    @Override
    @Transactional
    public InvoiceResponse create(InvoiceRequest invoiceRequest) {
        var group = groupRepository
                .findByIdAndUserId(UUID.fromString(invoiceRequest.groupId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Group not found"));
        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(invoiceRequest.policyId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found"));
        var invoice = invoiceMapper.toInvoiceEntity(invoiceRequest, currentUserProvider.getUserId(), group, policy, sequenceNumberGenerator);
        var savedInvoice = repository.save(invoice);
        return invoiceMapper.toInvoiceResponse(savedInvoice);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getById(String id) {
        var invoice = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found for the ID = " + id));
        return invoiceMapper.toInvoiceResponse(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponse> listAll() {
        return repository.findByUserId(currentUserProvider.getUserId())
                .stream()
                .map(invoiceMapper::toInvoiceResponse)
                .toList();
    }

    @Override
    @Transactional
    public InvoiceResponse update(String id, InvoiceRequest invoiceRequest) {
        var group = groupRepository
                .findByIdAndUserId(UUID.fromString(invoiceRequest.groupId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Group not found"));
        var policy = policyRepository
                .findByIdAndUserId(UUID.fromString(invoiceRequest.policyId()), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found"));
        var invoice = repository.findByIdAndUserId(UUID.fromString(id), currentUserProvider.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found for the ID = " + id));
        invoiceMapper.updateInvoiceMapper(invoiceRequest, invoice, currentUserProvider.getUserId(), group, policy);
        var updatedInvoice = repository.save(invoice);
        return invoiceMapper.toInvoiceResponse(updatedInvoice);
    }

    @Override
    public void delete(String id) {
        var uuid = UUID.fromString(id);
        if (!repository.existsByIdAndUserId(uuid, currentUserProvider.getUserId())) {
            throw new IllegalArgumentException("Invoice details Not Found: " + id);
        }
        repository.deleteById(uuid);
    }
}
