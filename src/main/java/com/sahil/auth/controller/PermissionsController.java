package com.sahil.auth.controller;

import com.sahil.auth.dto.GenericResponseDto;
import com.sahil.auth.dto.request.PermissionsRequest;
import com.sahil.auth.dto.response.PermissionsResponse;
import com.sahil.auth.service.PermissionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionsController {

    private final PermissionsService permissionsService;

    @PostMapping
    public ResponseEntity<GenericResponseDto> create(@RequestBody PermissionsRequest request) {
        PermissionsResponse res = permissionsService.createPermission(request);
        return ResponseEntity.ok(new GenericResponseDto("Permission created", "SUCCESS"));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<PermissionsResponse> getById(@PathVariable String uuid) {
        return ResponseEntity.ok(permissionsService.getById(uuid));
    }

    @GetMapping
    public ResponseEntity<List<PermissionsResponse>> listAll() {
        return ResponseEntity.ok(permissionsService.listAll());
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<GenericResponseDto> update(@PathVariable String uuid, @RequestBody PermissionsRequest request) {
        permissionsService.updatePermission(uuid, request);
        return ResponseEntity.ok(new GenericResponseDto("Permission updated", "SUCCESS"));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<GenericResponseDto> delete(@PathVariable String uuid) {
        permissionsService.deletePermission(uuid);
        return ResponseEntity.ok(new GenericResponseDto("Permission deleted", "SUCCESS"));
    }
}
