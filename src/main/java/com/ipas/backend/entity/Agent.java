package com.ipas.backend.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Entity
@Table
@Getter
@Setter
public non-sealed class Agent extends BaseEntity {

    private String firstName;

    private String lastName;

    @Column(nullable = false, unique = true)
    private String contactNumber;

    @Column(unique = true, nullable = false)
    private String email;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> commissionStructure;

    @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Commission> commissions = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "policy_agent",
            joinColumns = @JoinColumn(name = "agent_id"),
            inverseJoinColumns = @JoinColumn(name = "policy_id")
    )
    private Set<GroupPolicy> policies = new HashSet<>();

    @Column(unique = true, nullable = false)
    private String idNumber;

    private String photo;
    

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agent that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
