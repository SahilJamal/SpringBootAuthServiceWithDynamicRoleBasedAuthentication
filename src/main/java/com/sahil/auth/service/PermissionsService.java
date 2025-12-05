package com.sahil.auth.service;

import com.sahil.auth.dto.request.PermissionsRequest;
import com.sahil.auth.dto.response.PermissionsResponse;

import java.util.List;

public interface PermissionsService {
    PermissionsResponse createPermission(PermissionsRequest request);
    PermissionsResponse getById(String uuid);
    List<PermissionsResponse> listAll();
    PermissionsResponse updatePermission(String uuid, PermissionsRequest request);
    void deletePermission(String uuid);
}
