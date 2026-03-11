package com.pawansf.sph.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String companyName;
    private String companyAddress;
    private String companyPhone;
    private String companyEmail;
    private String companyRegistrationNo;
    private String userName;
    private String userEmail;
    private String password;
    private String designation;
}
