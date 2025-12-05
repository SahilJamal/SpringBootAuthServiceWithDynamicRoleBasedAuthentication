package com.sahil.auth.config;

import com.sahil.auth.entity.Permissions;
import com.sahil.auth.entity.Role;
import com.sahil.auth.entity.User;
import com.sahil.auth.repository.PermissionsRepository;
import com.sahil.auth.repository.RoleRepository;
import com.sahil.auth.repository.UserRepository;
import com.sahil.auth.utils.RolePermissionsUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionsRepository permissionsRepository;
    private final PasswordEncoder passwordEncoder;
    private final RolePermissionsUtil rolePermissionsUtil;

    @Bean
    public CommandLineRunner initAdminData() {
        return args -> {
            // --- Step 1: Create ADMIN role if not exists ---
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> roleRepository.save(
                            Role.builder()
                                    .name("ADMIN")
                                    .build()
                    ));

            // --- Step 2: Create default permissions if needed ---
            // Example: you can add generic permissions or skip
            if (permissionsRepository.count() == 0) {
                Permissions userPermission = Permissions.builder()
                        .name("USER")
                        .canRead(true)
                        .canCreate(true)
                        .canUpdate(true)
                        .canDelete(true)
                        .build();

                Permissions postPermission = Permissions.builder()
                        .name("POST")
                        .canRead(true)
                        .canCreate(true)
                        .canUpdate(true)
                        .canDelete(true)
                        .build();
                permissionsRepository.saveAll(List.of(userPermission, postPermission));

                rolePermissionsUtil.assignPermissionToRole(adminRole.getUuid(), userPermission.getUuid());
                rolePermissionsUtil.assignPermissionToRole(adminRole.getUuid(), postPermission.getUuid());

            }

            // --- Step 3: Create Admin User if not exists ---
            String adminUsername = "admin";
            if (userRepository.findByUsername(adminUsername).isEmpty()) {
                User admin = User.builder()
                        .username(adminUsername)
                        .email("admin@example.com")
                        .password(passwordEncoder.encode("admin123")) // default password
                        .roleId(adminRole.getUuid())
                        .build();

                userRepository.save(admin);
                System.out.println("Admin user created: " + adminUsername + " / password: admin123");
            } else {
                System.out.println("Admin user already exists");
            }
        };
    }
}
