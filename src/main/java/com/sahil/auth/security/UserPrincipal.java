package com.sahil.auth.security;

import com.sahil.auth.entity.Permissions;
import com.sahil.auth.entity.Role;
import com.sahil.auth.entity.User;
import com.sahil.auth.repository.RoleRepository;
import com.sahil.auth.utils.RolePermissionsUtil;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    // Dependencies that can be autowired via static context
    private static RoleRepository roleRepository;
    private static RolePermissionsUtil rolePermissionsUtil;

    public UserPrincipal(Long id, String username, String password,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.authorities = authorities;
    }

    /**
     * Static dependency injection workaround for factory method.
     */
    @Component
    public static class Injector {
        public Injector(RoleRepository repo, RolePermissionsUtil util) {
            UserPrincipal.roleRepository = repo;
            UserPrincipal.rolePermissionsUtil = util;
        }
    }

    public static UserPrincipal create(User user) {
        List<GrantedAuthority> authorities = getUserAuthorities(user);
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }

    private static List<GrantedAuthority> getUserAuthorities(User user) {
        Set<String> privileges = new HashSet<>();

        // --- Add Role ---
        Role role = roleRepository.findById(user.getRoleId()).orElse(null);
        if (role != null) {
            privileges.add("ROLE_" + role.getName().toUpperCase());

            // --- Add permissions from role ---
            List<Permissions> permissions = rolePermissionsUtil.getPermissionsByRole(role.getUuid());
            for (Permissions p : permissions) {
                // You can store permission names like POST_READ, POST_CREATE, etc.
                if (p.isCanRead()) privileges.add(p.getName().toUpperCase() + "_READ");
                if (p.isCanCreate()) privileges.add(p.getName().toUpperCase() + "_CREATE");
                if (p.isCanUpdate()) privileges.add(p.getName().toUpperCase() + "_UPDATE");
                if (p.isCanDelete()) privileges.add(p.getName().toUpperCase() + "_DELETE");
            }
        }

        return privileges.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
