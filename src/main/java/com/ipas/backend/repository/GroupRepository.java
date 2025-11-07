package com.ipas.backend.repository;

import com.ipas.backend.entity.Groups;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupRepository extends JpaRepository<Groups, UUID> {

    @EntityGraph(attributePaths = "groupPolicies")
    Optional<Groups> findByIdAndUserId(UUID id, String userId);

    @Query("SELECT gp FROM Groups gp LEFT JOIN FETCH gp.groupPolicies WHERE gp.userId = :userId")
    List<Groups> findAllGroupByUser(String userId);

    boolean existsByIdAndUserId(UUID id, String userId);
}
