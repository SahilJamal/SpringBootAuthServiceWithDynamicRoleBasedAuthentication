package com.sahil.auth.service;

import com.sahil.auth.dto.request.UserRequest;
import com.sahil.auth.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);
    UserResponse getById(Long id);
    UserResponse getByUuid(String uuid);
    List<UserResponse> listAll();
    void deleteUser(Long id);
}
