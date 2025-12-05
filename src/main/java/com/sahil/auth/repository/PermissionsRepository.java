package com.sahil.auth.repository;

import com.sahil.auth.entity.Permissions;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionsRepository extends JpaRepository<Permissions, String> {
    Optional<Permissions> findByName(String name);
}