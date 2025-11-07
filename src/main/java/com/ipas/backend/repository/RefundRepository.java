package com.ipas.backend.repository;

import com.ipas.backend.entity.Refund;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {

    @EntityGraph(attributePaths = {"member", "policy", "receipt"})
    Optional<Refund> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"member", "policy", "receipt"})
    List<Refund> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);


}
