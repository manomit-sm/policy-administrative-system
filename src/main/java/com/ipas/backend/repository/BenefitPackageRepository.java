package com.ipas.backend.repository;

import com.ipas.backend.entity.BenefitPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BenefitPackageRepository extends JpaRepository<BenefitPackage, UUID> {
    boolean existsByProductTypes_IdAndBenefit_IdAndName(UUID productTypeId, UUID benefitId, String name);
    @Query("SELECT bp FROM BenefitPackage bp JOIN FETCH bp.productTypes JOIN FETCH bp.benefit WHERE bp.userId = :userId AND bp.id = :id")
    Optional<BenefitPackage> findByIdAndUserId(UUID id, String userId);

    @Query("SELECT bp FROM BenefitPackage bp JOIN FETCH bp.productTypes JOIN FETCH bp.benefit WHERE bp.userId = :userId")
    List<BenefitPackage> findAllBenefitPackageByUser(@Param("userId") String userId);

    boolean existsByIdAndUserId(UUID id, String userId);
    boolean existsByName(String name);
}
