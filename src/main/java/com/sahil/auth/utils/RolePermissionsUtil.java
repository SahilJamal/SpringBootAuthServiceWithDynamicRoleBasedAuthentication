package com.sahil.auth.utils;


import com.sahil.auth.entity.Permissions;
import com.sahil.auth.entity.RolePermissions;
import com.sahil.auth.entity.RolePermissionsEmbeddable;
import com.sahil.auth.repository.PermissionsRepository;
import com.sahil.auth.repository.RolePermissionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RolePermissionsUtil {

    private final RolePermissionsRepository rolePermissionsRepository;
    private final PermissionsRepository permissionsRepository;

    /**
     * Assign a permission to a role
     */
    @Transactional
    public void assignPermissionToRole(String roleId, String permissionId) {
        RolePermissionsEmbeddable embeddable = new RolePermissionsEmbeddable(roleId, permissionId);
        RolePermissions rolePermission = new RolePermissions();
        rolePermission.setRolePermissionsEmbeddable(embeddable);
        rolePermissionsRepository.save(rolePermission);
    }

    /**
     * Get all permissions for a given role
     */
    @Transactional(readOnly = true)
    public List<Permissions> getPermissionsByRole(String roleId) {
        List<RolePermissions> rolePermissionsList = rolePermissionsRepository.findByRolePermissionsEmbeddableRoleId(roleId);

        return rolePermissionsList.stream()
                .map(rp -> permissionsRepository.findById(rp.getRolePermissionsEmbeddable().getPermissionId())
                        .orElse(null))
                .filter(p -> p != null)
                .collect(Collectors.toList());
    }
}