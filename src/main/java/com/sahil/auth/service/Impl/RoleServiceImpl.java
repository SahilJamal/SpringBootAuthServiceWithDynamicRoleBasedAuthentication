package com.sahil.auth.service.Impl;

import com.sahil.auth.dto.request.PermissionsRequest;
import com.sahil.auth.dto.request.RoleRequest;
import com.sahil.auth.dto.response.RolePermissionResponseDto;
import com.sahil.auth.dto.response.RoleResponse;
import com.sahil.auth.entity.Permissions;
import com.sahil.auth.entity.Role;
import com.sahil.auth.exception.ResourceNotFoundException;
import com.sahil.auth.repository.PermissionsRepository;
import com.sahil.auth.repository.RolePermissionsRepository;
import com.sahil.auth.repository.RoleRepository;
import com.sahil.auth.service.RoleService;
import com.sahil.auth.utils.RolePermissionsUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionsRepository permissionsRepository;
    private final RolePermissionsRepository rolePermissionsRepository;
    private final RolePermissionsUtil rolePermissionsUtil;

    @Override
    public RoleResponse createRole(RoleRequest request) {
        Role role = Role.builder().name(request.getName()).build();
        Role savedRole = roleRepository.save(role);

        // Save permissions and role_permissions mapping (use util to assign)
        if (request.getPermissionsRequests() != null) {
            for (PermissionsRequest pr : request.getPermissionsRequests()) {
                // Option: reuse existing permission by name if present
                Permissions permission = permissionsRepository.findByName(pr.getName())
                        .orElseGet(() -> {
                            Permissions create = Permissions.builder()
                                    .name(pr.getName())
                                    .canRead(pr.isCanRead())
                                    .canCreate(pr.isCanCreate())
                                    .canUpdate(pr.isCanUpdate())
                                    .canDelete(pr.isCanDelete())
                                    .build();
                            return permissionsRepository.save(create);
                        });

                // use util to create mapping
                rolePermissionsUtil.assignPermissionToRole(savedRole.getUuid(), permission.getUuid());
            }
        }

        return getById(savedRole.getUuid());
    }

    @Override
    public RoleResponse getById(String uuid) {
        Role role = roleRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with uuid: " + uuid));

        // Use util to fetch permissions for role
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

        return RoleResponse.builder()
                .uuid(role.getUuid())
                .name(role.getName())
                .permissions(perms)
                .createdBy(role.getCreatedBy())
                .lastModifiedBy(role.getLastModifiedBy())
                .createdDate(role.getCreatedDate())
                .lastModifiedDate(role.getLastModifiedDate())
                .build();
    }

    @Override
    public List<RoleResponse> listAll() {
        return roleRepository.findAll().stream().map(r -> getById(r.getUuid())).collect(Collectors.toList());
    }

    @Override
    public RoleResponse updateRole(String uuid, RoleRequest request) {
        Role role = roleRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with uuid: " + uuid));
        role.setName(request.getName());
        roleRepository.save(role);

        // clear existing role-permissions and re-add
        rolePermissionsRepository.deleteByRolePermissionsEmbeddableRoleId(uuid);

        if (request.getPermissionsRequests() != null) {
            for (PermissionsRequest pr : request.getPermissionsRequests()) {
                Permissions permission = permissionsRepository.findByName(pr.getName())
                        .orElseGet(() -> {
                            Permissions create = Permissions.builder()
                                    .name(pr.getName())
                                    .canRead(pr.isCanRead())
                                    .canCreate(pr.isCanCreate())
                                    .canUpdate(pr.isCanUpdate())
                                    .canDelete(pr.isCanDelete())
                                    .build();
                            return permissionsRepository.save(create);
                        });

                // use util to create mapping
                rolePermissionsUtil.assignPermissionToRole(uuid, permission.getUuid());
            }
        }

        return getById(uuid);
    }

    @Override
    public void deleteRole(String uuid) {
        if (!roleRepository.existsById(uuid)) {
            throw new ResourceNotFoundException("Role not found with uuid: " + uuid);
        }
        // delete mappings first
        rolePermissionsRepository.deleteByRolePermissionsEmbeddableRoleId(uuid);
        roleRepository.deleteById(uuid);
    }
}
