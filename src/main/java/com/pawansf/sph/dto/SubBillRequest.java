package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubBillRequest {
    private Long subContractorId;
    private LocalDate startDate;
    private LocalDate endDate;
}
