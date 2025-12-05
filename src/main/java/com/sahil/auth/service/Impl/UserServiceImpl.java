package com.sahil.auth.service.Impl;

import com.sahil.auth.dto.request.UserRequest;
import com.sahil.auth.dto.response.RolePermissionResponseDto;
import com.sahil.auth.dto.response.UserResponse;
import com.sahil.auth.dto.response.UserRoleResponseDto;
import com.sahil.auth.entity.Permissions;
import com.sahil.auth.entity.Role;
import com.sahil.auth.entity.User;
import com.sahil.auth.exception.DuplicateResourceException;
import com.sahil.auth.exception.ResourceNotFoundException;
import com.sahil.auth.repository.PermissionsRepository;
import com.sahil.auth.repository.RolePermissionsRepository;
import com.sahil.auth.repository.RoleRepository;
import com.sahil.auth.repository.UserRepository;
import com.sahil.auth.service.UserService;
import com.sahil.auth.utils.RolePermissionsUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionsRepository rolePermissionsRepository; // keep for deletes if needed
    private final PermissionsRepository permissionsRepository;
    private final RolePermissionsUtil rolePermissionsUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // encode password in real app
                .roleId(request.getRoleId())
                .build();

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    @Override
    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToResponse(user);
    }

    @Override
    public UserResponse getByUuid(String uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with uuid: " + uuid));
        return mapToResponse(user);
    }

    @Override
    public List<UserResponse> listAll() {
        return userRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private UserResponse mapToResponse(User u) {
        UserRoleResponseDto roleDto = null;
        if (u.getRoleId() != null) {
            Role role = roleRepository.findById(u.getRoleId()).orElse(null);
            if (role != null) {
                // Use util to fetch permissions
                List<Permissions> permissions = rolePermissionsUtil.getPermissionsByRole(role.getUuid());
                List<RolePermissionResponseDto> perms = permissions.stream()
                        .map(p -> RolePermissionResponseDto.builder()
                                .name(p.getName())
                                .canRead(p.isCanRead())
                                .canCreate(p.isCanCreate())
                                .canUpdate(p.isCanUpdate())
                                .canDelete(p.isCanDelete())
                                .build())
                        .collect(Collectors.toList());
                roleDto = UserRoleResponseDto.builder().name(role.getName()).permissions(perms).build();
            }
        }

        return UserResponse.builder()
                .id(u.getId())
                .uuid(u.getUuid())
                .username(u.getUsername())
                .email(u.getEmail())
                .userRoleResponseDto(roleDto)
                .createdBy(u.getCreatedBy())
                .lastModifiedBy(u.getLastModifiedBy())
                .createdDate(u.getCreatedDate())
                .lastModifiedDate(u.getLastModifiedDate())
                .build();
    }
}
