package com.ipas.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table
@Getter
@Setter
public non-sealed class Groups extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String groupName;

    private String contactPerson;

    @Column(nullable = false, unique = true)
    private String contactEmail;

    private String contactNumber;

    private String groupType;

    @Column(columnDefinition = "TEXT")
    private String address;

    @OneToMany(mappedBy = "groups", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<GroupPolicy> groupPolicies = new HashSet<>();

    @OneToMany(mappedBy = "groups", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Member> members = new HashSet<>();

    @OneToMany(mappedBy = "groups", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Invoice> invoices = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Groups that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
