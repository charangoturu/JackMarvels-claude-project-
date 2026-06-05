package com.jackmarvels.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "JM_USER_MASTER")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMaster extends BaseEntity {

    @Column(name = "USERNAME", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "PASSWORD_HASH", nullable = false)
    private String passwordHash;

    @Column(name = "FULL_NAME", length = 100)
    private String fullName;

    @Column(name = "IS_ACTIVE", nullable = false)
    private boolean active = true;

    @Column(name = "PASSWORD_CHANGE_REQUIRED", nullable = false)
    private boolean passwordChangeRequired = false;

    // ─── Relationships ─────────────────────────────────────

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ROLE_ID", nullable = false)
    private Role role;                          // ← named "role" not "roleId"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SCHOOL_ID")
    private SchoolMaster school;               // ← null for Admin/Promoter users
}
