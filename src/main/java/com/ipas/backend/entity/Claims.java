package com.ipas.backend.entity;

import com.ipas.backend.enums.ClaimType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table
@Getter
@Setter
public non-sealed class Claims extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", referencedColumnName = "id", nullable = false)
    private GroupPolicy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", referencedColumnName = "id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "benefit_id", referencedColumnName = "id", nullable = false)
    private Benefit benefitTypes;

    @Enumerated(EnumType.STRING)
    private ClaimType claimType;

    @Column(nullable = false)
    private double claimAmount;


    @Column(nullable = false)
    private LocalDate claimDate;

    private String claimStatus;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String treatmentDetails;

    private List<String> supportingDocuments;

    private LocalDate incidentDate;

    private LocalDate notificationDate;

    @Column(unique = true, updatable = false)
    private String claimNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String incidentDescription;

    private String diagnosisConditions;

    private String facilityName;

    private String doctorName;

    private String priority;


    @OneToMany(mappedBy = "claims", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Payments> payments = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Claims that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @PrePersist
    public void prePersist() {
        claimStatus = "Pending Review";
    }
}
