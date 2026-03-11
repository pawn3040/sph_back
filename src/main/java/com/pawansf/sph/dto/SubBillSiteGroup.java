package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubBillSiteGroup {
    private String siteName;
    private List<SubBillItemDto> items;
}
