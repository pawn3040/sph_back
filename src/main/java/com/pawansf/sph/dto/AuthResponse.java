package com.pawansf.sph.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private Long userId;
    private String userName;
    private String email;
    private Long companyId;
    private String companyName;
    private boolean isAdmin;
}
