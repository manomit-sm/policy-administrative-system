package com.ipas.backend.repository;

import com.ipas.backend.entity.Claims;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClaimsRepository extends JpaRepository<Claims, UUID> {
    @EntityGraph(attributePaths = {"policy", "member", "benefitTypes", "payments"})
    Optional<Claims> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"policy", "member", "benefitTypes", "payments"})
    List<Claims> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);
}
