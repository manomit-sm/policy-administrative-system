package com.ipas.backend.repository;

import com.ipas.backend.entity.GroupPolicy;
import com.ipas.backend.entity.Member;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    @EntityGraph(attributePaths = {"policy", "groups", "benefitPackage", "dependents"})
    Optional<Member> findByIdAndUserId(UUID uuid, String userId);

    @Query("SELECT m FROM Member m LEFT JOIN FETCH m.dependents JOIN FETCH m.policy JOIN FETCH m.groups JOIN FETCH m.benefitPackage WHERE m.userId = :userId")
    List<Member> findAllMemberByUser(String userId);

    boolean existsByIdAndUserId(UUID uuid, String userId);

    boolean existsByIdAndUserIdAndPolicy(UUID uuid, String userId, GroupPolicy policy);
}
