package com.sahil.auth.repository;

import com.sahil.auth.entity.RolePermissions;
import com.sahil.auth.entity.RolePermissionsEmbeddable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolePermissionsRepository extends JpaRepository<RolePermissions, RolePermissionsEmbeddable> {
    List<RolePermissions> findByRolePermissionsEmbeddableRoleId(String roleId);
    List<RolePermissions> findByRolePermissionsEmbeddablePermissionId(String permissionId);
    void deleteByRolePermissionsEmbeddableRoleId(String roleId);
}