package com.ipas.backend.repository;

import com.ipas.backend.entity.Agent;
import com.ipas.backend.entity.Commission;
import com.ipas.backend.entity.GroupPolicy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommissionRepository extends JpaRepository<Commission, UUID> {

    @EntityGraph(attributePaths = {"agent", "policy"})
    Optional<Commission> findByIdAndUserId(UUID uuid, String userId);

    @EntityGraph(attributePaths = {"agent", "policy"})
    List<Commission> findByUserId(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);

    boolean existsByAgentAndPolicy(Agent agent, GroupPolicy policy);
}
