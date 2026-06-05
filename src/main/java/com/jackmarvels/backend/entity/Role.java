package com.jackmarvels.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "JM_ROLE_MASTER")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Role extends BaseEntity {

    @Column(name = "ROLE_NAME", nullable = false, unique = true, length = 50)
    private String roleName;

    @Column(name = "DESCRIPTION", length = 200)
    private String description;
}
