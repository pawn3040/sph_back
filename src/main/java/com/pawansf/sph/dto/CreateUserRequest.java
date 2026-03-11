package com.pawansf.sph.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {
    private String name;
    private String email;
    private String password;
    private String employeeId;
    private String designation;
    private List<PermissionDto> permissions;
}
