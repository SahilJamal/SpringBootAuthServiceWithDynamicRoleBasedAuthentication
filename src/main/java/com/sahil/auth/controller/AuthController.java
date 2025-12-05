package com.sahil.auth.controller;

import com.sahil.auth.dto.request.LoginRequest;
import com.sahil.auth.dto.request.RefreshTokenRequest;
import com.sahil.auth.dto.response.AuthResponse;
import com.sahil.auth.entity.RefreshToken;
import com.sahil.auth.exception.JwtValidationException;
import com.sahil.auth.repository.UserRepository;
import com.sahil.auth.service.RefreshTokenService;
import com.sahil.auth.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        var user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail())
                .orElseThrow(() -> new JwtValidationException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new JwtValidationException("Invalid credentials");
        }

        // Generate tokens
        Map<String, Object> claims = Map.of(
                "username", user.getUsername(),
                "email", user.getEmail()
        );

        String accessToken = jwtUtils.generateAccessToken(user.getUuid(), claims);
        String refreshToken = jwtUtils.generateRefreshToken(user.getUuid());

        // Store refresh token
        var refreshClaims = jwtUtils.getAllClaims(refreshToken);
        refreshTokenService.create(user.getUuid(), refreshToken, refreshClaims.getId(), jwtUtils.getRefreshTokenMillis());

        AuthResponse response = AuthResponse.builder()
                .userUuid(user.getUuid())
                .username(user.getUsername())
                .email(user.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        jwtUtils.validateTokenOrThrow(request.getRefreshToken());

        var claims = jwtUtils.getAllClaims(request.getRefreshToken());
        String jti = claims.getId();
        String userUuid = claims.getSubject();

        // Verify server-side stored token
        RefreshToken stored = refreshTokenService.verifyAndGet(jti);

        // Revoke old refresh token
        refreshTokenService.revoke(jti);

        var user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new JwtValidationException("User not found"));

        Map<String, Object> newClaims = new HashMap<>();
        newClaims.put("username", user.getUsername());
        newClaims.put("email", user.getEmail());

        String newAccessToken = jwtUtils.generateAccessToken(userUuid, newClaims);
        String newRefreshToken = jwtUtils.generateRefreshToken(userUuid);

        // Store new refresh token
        String newJti = jwtUtils.getAllClaims(newRefreshToken).getId();
        refreshTokenService.create(userUuid, newRefreshToken, newJti, jwtUtils.getRefreshTokenMillis());

        AuthResponse response = AuthResponse.builder()
                .userUuid(user.getUuid())
                .username(user.getUsername())
                .email(user.getEmail())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();

        return ResponseEntity.ok(response);
    }
}
