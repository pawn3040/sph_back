package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubBillResponse {
    private Long id;
    private Long subContractorId;
    private String subContractorName;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<SubBillSiteGroup> siteGroups;
    private BigDecimal totalAmount;
    private List<SubBillAdvanceDto> advances;
    private BigDecimal totalAdvance;
    private BigDecimal pastBillBalance;
    private BigDecimal partialPayment;
    private BigDecimal payableAmount;
    private boolean isFinalized;
    private LocalDate finalizedDate;
}
