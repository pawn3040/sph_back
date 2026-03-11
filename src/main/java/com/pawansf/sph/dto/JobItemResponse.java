package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobItemResponse {
    private Long id;
    private Long companyItemId;
    private String itemName;
    private String sizeDescription;
    private int quantity;
    private BigDecimal clientCost;
    private BigDecimal subcontractorCost;
    private List<AssignmentResponse> assignments;
}
