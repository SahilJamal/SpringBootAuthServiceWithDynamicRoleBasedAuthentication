package com.sahil.auth.utils;

import com.sahil.auth.exception.JwtValidationException;
import io.jsonwebtoken.*;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Getter
public class JwtUtils {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final long accessTokenMillis;
    private final long refreshTokenMillis;
    private final String issuer;

    public JwtUtils(PrivateKey privateKey, PublicKey publicKey,
                    long accessTokenMillis, long refreshTokenMillis, String issuer) {
        this.privateKey = privateKey;
        this.publicKey = publicKey;
        this.accessTokenMillis = accessTokenMillis;
        this.refreshTokenMillis = refreshTokenMillis;
        this.issuer = issuer;
    }

    public String generateAccessToken(String subject, Map<String, Object> claims) {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(issuer)
                .subject(subject)
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(accessTokenMillis)))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public String generateRefreshToken(String subject) {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(issuer)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(refreshTokenMillis)))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public Jws<Claims> parseToken(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token);
    }

    public void validateTokenOrThrow(String token) {
        try {
            parseToken(token);
        } catch (ExpiredJwtException e) {
            log.warn("JWT expired: {}", e.getMessage());
            throw new JwtValidationException("Token expired", e);
        } catch (UnsupportedJwtException e) {
            throw new JwtValidationException("Unsupported JWT", e);
        } catch (MalformedJwtException e) {
            throw new JwtValidationException("Malformed JWT", e);
        } catch (SecurityException e) {
            throw new JwtValidationException("Invalid signature", e);
        } catch (IllegalArgumentException e) {
            throw new JwtValidationException("Empty or invalid token", e);
        }
    }

    public String getSubject(String token) {
        return parseToken(token).getPayload().getSubject();
    }

    public Claims getAllClaims(String token) {
        return parseToken(token).getPayload();
    }
}
