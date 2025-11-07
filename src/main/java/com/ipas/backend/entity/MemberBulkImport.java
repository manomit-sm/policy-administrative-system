package com.ipas.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
public non-sealed class MemberBulkImport extends BaseEntity {

    private String fileName;

    private String status;

    private int totalRecords;

    private int successfulRecords;

    private int failureRecords;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MemberBulkImport that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
