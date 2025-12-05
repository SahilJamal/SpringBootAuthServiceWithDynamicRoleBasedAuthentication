package com.sahil.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    private String id; // store JWT id (jti) or a random UUID

    private String userId; // user uuid or id

    @Lob
    @Column(columnDefinition = "TEXT")
    private String token; // full JWT refresh token (optional, you can store only id)

    private Instant issuedAt;

    private Instant expiresAt;

    private boolean revoked;
}
