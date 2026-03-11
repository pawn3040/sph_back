package com.pawansf.sph.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubContractorRequest {
    private String name;
    private String idNumber;
    private String bankName;
    private String bankBranch;
    private String accountNo;
    private LocalDate joinedDate;
}
