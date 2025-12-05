package com.sahil.auth.controller;

import com.sahil.auth.dto.GenericResponseDto;
import com.sahil.auth.dto.request.UserRequest;
import com.sahil.auth.dto.response.UserResponse;
import com.sahil.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // CREATE
    @PostMapping
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    public ResponseEntity<UserResponse> create(@RequestBody UserRequest request) {
        UserResponse created = userService.createUser(request);
        return ResponseEntity.ok(created);
    }

    // READ (get by ID)
    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    // READ (get by UUID)
    @GetMapping("/uuid/{uuid}")
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<UserResponse> getByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(userService.getByUuid(uuid));
    }

    // READ ALL
    @GetMapping
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<List<UserResponse>> listAll() {
        return ResponseEntity.ok(userService.listAll());
    }

    // DELETE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'DELETE')")
    public ResponseEntity<GenericResponseDto> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new GenericResponseDto("User deleted", "SUCCESS"));
    }
}
