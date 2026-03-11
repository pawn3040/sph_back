package com.pawansf.sph.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String employeeId;
    private String designation;
    private boolean isAdmin;
    private Long createdById;
    private String createdByName;
    private List<PermissionDto> permissions;
    private String createdAt;
}
