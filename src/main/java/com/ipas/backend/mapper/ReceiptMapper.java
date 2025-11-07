package com.ipas.backend.mapper;

import com.ipas.backend.dto.request.ReceiptRequest;
import com.ipas.backend.dto.response.ReceiptResponse;
import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.entity.Invoice;
import com.ipas.backend.entity.Receipt;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReceiptMapper {

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "invoice", expression = "java(invoice)")
    Receipt toReceiptEntity(ReceiptRequest receiptRequest, String userId, @Context GroupPolicy policy, @Context Invoice invoice);

    @Mapping(target = "groupId", source = "receipt.invoice.groups.id")
    @Mapping(target = "groupName", source = "receipt.invoice.groups.groupName")
    @Mapping(target = "policyId", source = "receipt.policy.id")
    @Mapping(target = "policyNumber", source = "receipt.policy.policyNumber")
    @Mapping(target = "invoiceNumber", source = "receipt.invoice.invoiceNumber")
    ReceiptResponse toReceiptResponse(Receipt receipt);

    @Mapping(target = "userId", expression = "java(userId)")
    @Mapping(target = "policy", expression = "java(policy)")
    @Mapping(target = "invoice", expression = "java(invoice)")
    void updateReceiptMapper(ReceiptRequest receiptRequest, @MappingTarget Receipt receipt, String userId, @Context GroupPolicy policy, @Context Invoice invoice);

}
