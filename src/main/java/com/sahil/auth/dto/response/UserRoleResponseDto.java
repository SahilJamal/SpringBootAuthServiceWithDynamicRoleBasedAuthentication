package com.sahil.auth.dto.response;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRoleResponseDto {
    private String name;
    private List<RolePermissionResponseDto> permissions;
}
