package com.sahil.auth.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleResponse {
    private String uuid;
    private String name;
    private List<RolePermissionResponseDto> permissions;
    private LocalDate createdDate;
    private LocalDate lastModifiedDate;
    private String createdBy;
    private String lastModifiedBy;
}