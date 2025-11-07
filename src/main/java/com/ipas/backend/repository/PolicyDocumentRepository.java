package com.ipas.backend.repository;

import com.ipas.backend.entity.PolicyDocuments;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PolicyDocumentRepository extends JpaRepository<PolicyDocuments, UUID> {
    Optional<PolicyDocuments> findByIdAndPolicyId(UUID id, UUID policyId);
}
