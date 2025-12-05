package com.sahil.auth.service.Impl;

import com.sahil.auth.entity.RefreshToken;
import com.sahil.auth.exception.JwtValidationException;
import com.sahil.auth.repository.RefreshTokenRepository;
import com.sahil.auth.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository repo;

    @Override
    public RefreshToken create(String userId, String refreshJwt, String jti, long expiresMillis) {
        // Fetch all existing tokens for this user
        List<RefreshToken> existingTokens = repo.findAllByUserId(userId);

        repo.deleteAll(existingTokens);

        // Create the new active token
        RefreshToken newToken = RefreshToken.builder()
                .id(jti)
                .userId(userId)
                .token(refreshJwt)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusMillis(expiresMillis))
                .revoked(false)
                .build();

        return repo.save(newToken);
    }


    @Override
    public RefreshToken verifyAndGet(String jti) {
        RefreshToken t = repo.findByIdAndRevokedFalse(jti)
                .orElseThrow(() -> new JwtValidationException("Refresh token not found or revoked"));

        if (t.getExpiresAt().isBefore(Instant.now())) {
            throw new JwtValidationException("Refresh token expired");
        }
        return t;
    }

    @Override
    public void revoke(String jti) {
        repo.findById(jti).ifPresent(rt -> {
            rt.setRevoked(true);
            repo.save(rt);
        });
    }
}
