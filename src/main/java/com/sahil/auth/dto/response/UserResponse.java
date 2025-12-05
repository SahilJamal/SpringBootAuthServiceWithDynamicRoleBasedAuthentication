package com.sahil.auth.dto.response;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String uuid;
    private String username;
    private String email;
    private UserRoleResponseDto userRoleResponseDto;
    private LocalDate createdDate;
    private LocalDate lastModifiedDate;
    private String createdBy;
    private String lastModifiedBy;
}