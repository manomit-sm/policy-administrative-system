package com.ipas.backend.entity;


import com.ipas.backend.enums.BenefitTier;
import com.ipas.backend.enums.CoverageType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table
@Getter
@Setter
public non-sealed class BenefitPackage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_type_id", referencedColumnName = "id", nullable = false)
    private ProductTypes productTypes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "benefit_id", referencedColumnName = "id", nullable = false)
    private Benefit benefit;

    @OneToMany(mappedBy = "benefitPackage", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<GroupPolicy> groupPolicies = new HashSet<>();

    private double cost;

    @Enumerated(EnumType.STRING)
    private BenefitTier benefitTier;

    private long coverAmount;

    private int coverPercentage;

    private String name;


}
