package com.ipas.backend.repository;

import com.ipas.backend.entity.Payments;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payments, UUID> {

    @EntityGraph(attributePaths = {"claims"})
    Optional<Payments> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"claims"})
    List<Payments> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);
}
