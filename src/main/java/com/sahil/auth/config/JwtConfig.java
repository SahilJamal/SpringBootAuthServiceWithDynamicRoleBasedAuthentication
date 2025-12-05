package com.sahil.auth.config;

import com.sahil.auth.utils.JwtUtils;
import com.sahil.auth.utils.PemUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.PrivateKey;
import java.security.PublicKey;

@Configuration
public class JwtConfig {
    @Value("${app.jwt.private-key}")
    private String privateKeyPath;

    @Value("${app.jwt.public-key}")
    private String publicKeyPath;

    @Value("${app.jwt.access-token-ms}") // 15 minutes default
    private long accessTokenMs;

    @Value("${app.jwt.refresh-token-ms}") // 14 days default
    private long refreshTokenMs;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Bean
    public JwtUtils jwtUtils() throws Exception {
        PrivateKey privateKey = PemUtils.readPrivateKeyFromPem(privateKeyPath, "RSA");
        PublicKey publicKey = PemUtils.readPublicKeyFromPem(publicKeyPath, "RSA");
        return new JwtUtils(privateKey, publicKey, accessTokenMs, refreshTokenMs, issuer);
    }
}
