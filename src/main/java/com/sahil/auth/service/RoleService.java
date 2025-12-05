package com.sahil.auth.service;

import com.sahil.auth.dto.request.RoleRequest;
import com.sahil.auth.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    RoleResponse createRole(RoleRequest request);
    RoleResponse getById(String uuid);
    List<RoleResponse> listAll();
    RoleResponse updateRole(String uuid, RoleRequest request);
    void deleteRole(String uuid);
}
