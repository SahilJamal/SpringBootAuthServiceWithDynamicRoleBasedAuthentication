package com.sahil.auth.utils;

import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.*;
import java.util.Base64;

public final class PemUtils {

    private PemUtils() {}

    public static PrivateKey readPrivateKeyFromPem(String resourcePath, String algorithm) throws Exception {
        String pem = readResource(resourcePath);
        pem = pem.replaceAll("-----BEGIN ([A-Z ]+)-----", "")
                .replaceAll("-----END ([A-Z ]+)-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(pem);

        // Try PKCS#8 first
        try {
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
            KeyFactory kf = KeyFactory.getInstance(algorithm);
            return kf.generatePrivate(keySpec);
        } catch (Exception e) {
            // maybe it's PKCS#1 (BEGIN RSA PRIVATE KEY) -> convert to PKCS#8
            // PKCS#1 parsing omitted for brevity; better to provide PKCS#8 in production
            throw new IllegalArgumentException("Private key must be in PKCS#8 format (BEGIN PRIVATE KEY).", e);
        }
    }

    public static PublicKey readPublicKeyFromPem(String resourcePath, String algorithm) throws Exception {
        String pem = readResource(resourcePath);
        pem = pem.replaceAll("-----BEGIN ([A-Z ]+)-----", "")
                .replaceAll("-----END ([A-Z ]+)-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(pem);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance(algorithm);
        return kf.generatePublic(keySpec);
    }

    private static String readResource(String resourcePath) throws Exception {
        InputStream in = PemUtils.class.getResourceAsStream(resourcePath);
        if (in == null) throw new IllegalArgumentException("Resource not found: " + resourcePath);
        return IOUtils.toString(in, StandardCharsets.UTF_8);
    }
}

