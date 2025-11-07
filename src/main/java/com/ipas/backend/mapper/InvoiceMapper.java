package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.InvoiceRequest;
import com.ipas.backend.dto.response.InvoiceResponse;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.entity.Groups;
import com.ipas.backend.entity.Invoice;
import com.ipas.backend.util.SequenceNumberGenerator;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface InvoiceMapper {

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "groups", expression = "java(groups)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "invoiceNumber", expression = "java(invoiceNumberGenerator.generate(\"invoice_seq\", \"INVOICE\"))")
    Invoice toInvoiceEntity(InvoiceRequest invoiceRequest, String userId, @Context Groups groups, @Context GroupPolicy policy, @Context SequenceNumberGenerator invoiceNumberGenerator);

    @Mapping(target = "receiptSummaries", source = "receipt")
    @Mapping(target = "groupId", source = "invoice.groups.id")
    @Mapping(target = "groupName", source = "invoice.groups.groupName")
    @Mapping(target = "policyId", source = "invoice.policy.id")
    @Mapping(target = "policyNumber", source = "invoice.policy.policyNumber")
    InvoiceResponse toInvoiceResponse(Invoice invoice);

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "groups", expression = "java(groups)")
    @Mapping(target = "policy", expression = "java(policy)")
    void updateInvoiceMapper(InvoiceRequest invoiceRequest, @MappingTarget Invoice invoice, String userId, @Context Groups groups, @Context GroupPolicy policy);


}
