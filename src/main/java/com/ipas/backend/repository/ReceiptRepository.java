package com.ipas.backend.repository;

import com.ipas.backend.entity.Receipt;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReceiptRepository extends JpaRepository<Receipt, UUID> {

    @EntityGraph(attributePaths = {"invoice", "policy"})
    Optional<Receipt> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"invoice", "policy"})
    List<Receipt> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);
}
