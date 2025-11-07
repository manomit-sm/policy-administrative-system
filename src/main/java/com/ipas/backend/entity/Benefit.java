package com.ipas.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@EqualsAndHashCode(callSuper = false)
@Entity
@Data
public non-sealed class Benefit extends BaseEntity {

    @Column(unique = true)
    private String name;

    private String description;

    @OneToMany(mappedBy = "benefit", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<BenefitPackage> benefitPackages = new HashSet<>();
}
