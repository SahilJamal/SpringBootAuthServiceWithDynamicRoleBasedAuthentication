package com.sahil.auth.service;

import com.sahil.auth.entity.RefreshToken;

public interface RefreshTokenService {
    RefreshToken create(String userId, String refreshJwt, String jti, long expiresMillis);
    RefreshToken verifyAndGet(String jti);
    void revoke(String jti);
}
