package com.ipas.backend.repository;

import com.ipas.backend.entity.Benefit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BenefitRepository extends JpaRepository<Benefit, UUID> {
    boolean existsByName(String name);
    Optional<Benefit> findByIdAndUserId(UUID id, String userId);
    List<Benefit> findByUserId(String userId);
    boolean existsByIdAndUserId(UUID id, String userId);
}
