package com.sahil.auth.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "role_permissions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RolePermissions {
    @EmbeddedId
    private RolePermissionsEmbeddable rolePermissionsEmbeddable;
}
