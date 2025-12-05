package com.sahil.auth.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthResponse {
    private String userUuid;
    private String username;
    private String email;
    private String accessToken;
    private String refreshToken;
}
