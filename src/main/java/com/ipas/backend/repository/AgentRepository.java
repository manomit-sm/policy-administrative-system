package com.ipas.backend.repository;

import com.ipas.backend.entity.Agent;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgentRepository extends JpaRepository<Agent, UUID> {
    @EntityGraph(attributePaths = {"commissions", "policies"})
    Optional<Agent> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"commissions", "policies"})
    List<Agent> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);
}
