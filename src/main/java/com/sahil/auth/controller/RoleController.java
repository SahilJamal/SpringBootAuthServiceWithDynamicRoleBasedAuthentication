package com.sahil.auth.controller;

import com.sahil.auth.dto.GenericResponseDto;
import com.sahil.auth.dto.request.RoleRequest;
import com.sahil.auth.dto.response.RoleResponse;
import com.sahil.auth.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    public ResponseEntity<RoleResponse> create(@RequestBody RoleRequest request) {
        RoleResponse response = roleService.createRole(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<RoleResponse> getById(@PathVariable String uuid) {
        return ResponseEntity.ok(roleService.getById(uuid));
    }

    @GetMapping
    public ResponseEntity<List<RoleResponse>> listAll() {
        return ResponseEntity.ok(roleService.listAll());
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<RoleResponse> update(@PathVariable String uuid, @RequestBody RoleRequest request) {
        RoleResponse response = roleService.updateRole(uuid, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<GenericResponseDto> delete(@PathVariable String uuid) {
        roleService.deleteRole(uuid);
        return ResponseEntity.ok(new GenericResponseDto("Role deleted", "SUCCESS"));
    }
}
