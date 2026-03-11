package com.pawansf.sph.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentRequest {
    private Long jobItemId;
    private Long subContractorId;
    private int quantity;
}
