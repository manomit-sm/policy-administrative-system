package com.ipas.backend.repository;

import com.ipas.backend.entity.Invoice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    @EntityGraph(attributePaths = {"groups", "policy", "receipt"})
    Optional<Invoice> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"groups", "policy", "receipt"})
    List<Invoice> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);
}
