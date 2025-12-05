package com.sahil.auth.dto.request;


import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleRequest {
    private String name;
    private List<PermissionsRequest> permissionsRequests;
}
