package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyItemRequest {
    private Long itemId;
    private BigDecimal clientCost;
    private BigDecimal subcontractorCost;
}
