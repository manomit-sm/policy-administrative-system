package com.ipas.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@MappedSuperclass
@Data
@Access(AccessType.FIELD)
public abstract sealed class BaseEntity
        permits
        GroupPolicy,
        Member,
        ProductTypes,
        Dependents,
        Claims,
        Invoice,
        Receipt,
        Payments,
        Refund,
        PolicyDocuments,
        MemberBulkImport,
        Groups,
        AuditLog,
        BenefitPackage,
        Benefit,
        Premium,
        Agent,
        Commission {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.UUID)
    protected UUID id;

    protected String userId;

    @Column(nullable = false, updatable = false)
    protected LocalDateTime createdAt;

    @Column(nullable = false)
    protected LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
