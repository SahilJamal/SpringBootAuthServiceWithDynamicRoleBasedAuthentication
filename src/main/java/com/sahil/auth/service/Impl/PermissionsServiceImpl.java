package com.sahil.auth.service.Impl;

import com.sahil.auth.dto.request.PermissionsRequest;
import com.sahil.auth.dto.response.PermissionsResponse;
import com.sahil.auth.entity.Permissions;
import com.sahil.auth.exception.ResourceNotFoundException;
import com.sahil.auth.repository.PermissionsRepository;
import com.sahil.auth.service.PermissionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PermissionsServiceImpl implements PermissionsService {

    private final PermissionsRepository permissionsRepository;

    @Override
    public PermissionsResponse createPermission(PermissionsRequest request) {
        Permissions p = Permissions.builder()
                .name(request.getName())
                .canRead(request.isCanRead())
                .canCreate(request.isCanCreate())
                .canUpdate(request.isCanUpdate())
                .canDelete(request.isCanDelete())
                .build();
        Permissions saved = permissionsRepository.save(p);
        return mapToResponse(saved);
    }

    @Override
    public PermissionsResponse getById(String uuid) {
        return permissionsRepository.findById(uuid)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with uuid: " + uuid));
    }

    @Override
    public List<PermissionsResponse> listAll() {
        return permissionsRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public PermissionsResponse updatePermission(String uuid, PermissionsRequest request) {
        Permissions p = permissionsRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with uuid: " + uuid));
        p.setName(request.getName());
        p.setCanRead(request.isCanRead());
        p.setCanCreate(request.isCanCreate());
        p.setCanUpdate(request.isCanUpdate());
        p.setCanDelete(request.isCanDelete());
        Permissions saved = permissionsRepository.save(p);
        return mapToResponse(saved);
    }

    @Override
    public void deletePermission(String uuid) {
        if (!permissionsRepository.existsById(uuid)) {
            throw new ResourceNotFoundException("Permission not found with uuid: " + uuid);
        }
        permissionsRepository.deleteById(uuid);
    }

    private PermissionsResponse mapToResponse(Permissions p) {
        return PermissionsResponse.builder()
                .uuid(p.getUuid())
                .name(p.getName())
                .canRead(p.isCanRead())
                .canCreate(p.isCanCreate())
                .canUpdate(p.isCanUpdate())
                .canDelete(p.isCanDelete())
                .createdBy(p.getCreatedBy())
                .lastModifiedBy(p.getLastModifiedBy())
                .createdDate(p.getCreatedDate())
                .lastModifiedDate(p.getLastModifiedDate())
                .build();
    }
}
