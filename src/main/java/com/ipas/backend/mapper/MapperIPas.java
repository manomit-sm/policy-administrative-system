package com.ipas.backend.mapper;

import com.ipas.backend.dto.response.BenefitResponse;
import com.ipas.backend.dto.response.PolicyDocumentDetails;
import com.ipas.backend.dto.response.ProductTypeResponse;
import com.ipas.backend.entity.Benefit;
import com.ipas.backend.entity.PolicyDocuments;
import com.ipas.backend.entity.ProductTypes;
import org.springframework.stereotype.Component;

@Component
public class MapperIPas {

    public ProductTypeResponse toResponseProductType(ProductTypes p) {
        ProductTypeResponse r = new ProductTypeResponse();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        return r;
    }
    public PolicyDocumentDetails toPolicyDocuments(PolicyDocuments policyDocument, String documentUrl) {
        return new PolicyDocumentDetails(
          policyDocument.getPolicy().getPolicyNumber(),
          policyDocument.getPolicy().getGroups().getGroupName(),
          policyDocument.getCreatedAt(),
          policyDocument.getPolicy().getStatus(),
          documentUrl,
          policyDocument.getPolicy().getId().toString(),
          policyDocument.getId().toString()
        );
    }

    public BenefitResponse toResponseBenefit(Benefit b) {
        BenefitResponse r = new BenefitResponse();
        r.setId(b.getId());
        r.setName(b.getName());
        r.setDescription(b.getDescription());
        return r;
    }
}
