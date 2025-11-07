package com.ipas.backend.entity;


import com.ipas.backend.enums.EmploymentStatus;
import com.ipas.backend.enums.Gender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table
@Getter
@Setter
public non-sealed class Member extends BaseEntity {

    private String firstName;

    private String lastName;

    @Column(unique = true, nullable = false)
    private String idNumber;

    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Gender gender;

    @Column(unique = true, nullable = false)
    private String email;

    private String phoneNumber;

    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmploymentStatus employmentStatus;

    private String employer;

    private String jobTitle;

    private String passportNumber;

    private String status;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", referencedColumnName = "id", nullable = false)
    private Groups groups;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", referencedColumnName = "id", nullable = false)
    private GroupPolicy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "benefit_package_id", referencedColumnName = "id", nullable = false)
    private BenefitPackage benefitPackage;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Dependents> dependents = new HashSet<>();


    public void addDependents(List<Dependents> dependentsList) {
        dependentsList.forEach(this::addDependent);
    }

    public void addDependent(Dependents dependent) {
        dependent.setMember(this);
        this.dependents.add(dependent);
    }

    public List<Dependents> getDependents() {
        return List.copyOf(this.dependents);
    }

    public void removeDependentsNotIn(Set<UUID> incomingIds) {
        this.dependents.removeIf(d -> !incomingIds.contains(d.getId()));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @PrePersist
    public void prePersist() {
        status = "active";
    }

}
