package com.jackmarvels.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SCHOOL_MASTER")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolMaster extends BaseEntity {

    @Column(name = "SCHOOL_CODE", nullable = false, unique = true, length = 20)
    private String schoolCode;

    @Column(name = "SCHOOL_NAME", nullable = false, length = 150)
    private String schoolName;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "ADDRESS", nullable = false, length = 300)
    private String address;

    @Column(name = "CITY", length = 100)
    private String city;

    @Column(name = "STATE", length = 100)
    private String state;

    @Column(name = "PINCODE", length = 10)
    private String pincode;

    @Column(name = "CONTACT_NAME", length = 100)
    private String contactName;

    @Column(name = "CONTACT_PHONE", length = 15)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private SchoolStatus status = SchoolStatus.ACTIVE;

    // ─── Who created this school ───────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CREATED_BY_USER_ID")
    private UserMaster createdBy;

    @Column(name = "CREATED_BY_ROLE", length = 50)
    private String createdByRole;

    public enum SchoolStatus {
        ACTIVE, INACTIVE
    }

}
