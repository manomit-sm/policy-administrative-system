package com.ipas.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@EqualsAndHashCode(callSuper = false)
@Entity
@Data
public non-sealed class ProductTypes extends BaseEntity {

    @Column(unique = true)
    private String name;

    private String description;

    @OneToMany(mappedBy = "productTypes", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<BenefitPackage> benefitPackages = new HashSet<>();
}
