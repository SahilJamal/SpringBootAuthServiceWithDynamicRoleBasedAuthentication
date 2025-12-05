package com.sahil.auth.dto.response;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionsResponse {
    private String uuid;
    private String name;
    private boolean canRead;
    private boolean canCreate;
    private boolean canUpdate;
    private boolean canDelete;
    private LocalDate createdDate;
    private LocalDate lastModifiedDate;
    private String createdBy;
    private String lastModifiedBy;
}