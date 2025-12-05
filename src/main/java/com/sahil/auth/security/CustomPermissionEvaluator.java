package com.sahil.auth.security;

import com.sahil.auth.entity.Permissions;
import com.sahil.auth.entity.User;
import com.sahil.auth.repository.RoleRepository;
import com.sahil.auth.repository.UserRepository;
import com.sahil.auth.utils.RolePermissionsUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomPermissionEvaluator implements PermissionEvaluator {

    private final UserRepository userRepository;
    private final RolePermissionsUtil rolePermissionsUtil;
    private final RoleRepository roleRepository;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || targetDomainObject == null || !(permission instanceof String)) {
            return false;
        }

        // ✅ Handle both cases: string literal and domain object
        String targetType;
        if (targetDomainObject instanceof String) {
            // When using @PreAuthorize("hasPermission('USER', 'READ')")
            targetType = targetDomainObject.toString().toUpperCase();
        } else {
            // When using @PreAuthorize("hasPermission(#user, 'READ')")
            targetType = targetDomainObject.getClass().getSimpleName().toUpperCase();
        }

        return hasPrivilege(authentication, targetType, permission.toString().toUpperCase());
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        if (authentication == null || targetType == null || !(permission instanceof String)) {
            return false;
        }

        return hasPrivilege(authentication, targetType.toUpperCase(), permission.toString().toUpperCase());
    }

    /**
     * Core permission validation logic:
     * - Fetch user and their role
     * - Get all permissions for that role
     * - Check if permission matches target type and required action
     */
    private boolean hasPrivilege(Authentication auth, String targetType, String permission) {
        String username = auth.getName();

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return false;

        // ADMIN override
        if (isAdminRole(user.getRoleId())) {
            return true;
        }

        List<Permissions> rolePermissions = rolePermissionsUtil.getPermissionsByRole(user.getRoleId());

        for (Permissions p : rolePermissions) {
            if (p.getName() != null && p.getName().trim().equalsIgnoreCase(targetType.trim())) {
                switch (permission) {
                    case "READ":
                        return p.isCanRead();
                    case "CREATE":
                        return p.isCanCreate();
                    case "UPDATE":
                        return p.isCanUpdate();
                    case "DELETE":
                        return p.isCanDelete();
                    default:
                        return false;
                }
            }
        }

        System.out.println("NO MATCH FOUND for targetType: " + targetType);
        return false;
    }

    private boolean isAdminRole(String roleId) {
        return roleRepository.findById(roleId)
                .map(role -> "ADMIN".equalsIgnoreCase(role.getName()))
                .orElse(false);
    }
}
