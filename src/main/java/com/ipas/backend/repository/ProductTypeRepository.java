package com.ipas.backend.repository;

import com.ipas.backend.entity.Benefit;
import com.ipas.backend.entity.ProductTypes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductTypeRepository extends JpaRepository<ProductTypes, UUID> {
    boolean existsByName(String name);
    Optional<ProductTypes> findByIdAndUserId(UUID id, String userId);
    List<ProductTypes> findByUserId(String userId);
    boolean existsByIdAndUserId(UUID id, String userId);
}
