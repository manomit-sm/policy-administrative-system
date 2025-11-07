package com.ipas.backend.entity;

import com.ipas.backend.enums.Gender;
import com.ipas.backend.enums.Relationship;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table
@Getter
@Setter
public non-sealed class Dependents extends BaseEntity {

    private String firstName;

    private String lastName;

    private String idNumber;

    @Enumerated(EnumType.STRING)
    private Relationship relationship;

    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", referencedColumnName = "id", nullable = false)
    private Member member;

    private String status;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Dependents that)) return false;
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
