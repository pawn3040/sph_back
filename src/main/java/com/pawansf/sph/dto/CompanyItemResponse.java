package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyItemResponse {
    private Long id;
    private Long itemId;
    private String itemName;
    private String category;
    private String sizeDescription;
    private BigDecimal clientCost;
    private BigDecimal subcontractorCost;
}
