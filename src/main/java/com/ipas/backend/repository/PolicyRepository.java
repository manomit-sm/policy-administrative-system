package com.ipas.backend.repository;


import com.ipas.backend.entity.GroupPolicy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolicyRepository extends JpaRepository<GroupPolicy, UUID> {

    /* @Query("SELECT p FROM Policy p LEFT JOIN FETCH p.members")
    List<Policy> findAllWithMembers(); */
    @EntityGraph(attributePaths = "policyDocuments")
    Optional<GroupPolicy> findById(UUID id);

    @Query("SELECT p FROM GroupPolicy p LEFT JOIN FETCH p.policyDocuments JOIN FETCH p.groups WHERE p.userId = :cognitoUserId")
    List<GroupPolicy> findAllWithDocuments(@Param("cognitoUserId") String cognitoUserId);

    @Query("""
    SELECT DISTINCT p FROM GroupPolicy p
    JOIN FETCH p.groups g
    LEFT JOIN FETCH p.members m
    LEFT JOIN FETCH p.policyDocuments pd
    JOIN FETCH p.benefitPackage b WHERE p.userId = :userId
""")
    List<GroupPolicy> findPolicyWithMembersCount(@Param("userId") String userId);



    @EntityGraph(attributePaths = {"policyDocuments", "groups", "benefitPackage", "members"})
    Optional<GroupPolicy> findByIdAndUserId(UUID uuid, String userId);

    List<GroupPolicy> findByUserIdAndGroups_Id(String userId, UUID groupId);

}
