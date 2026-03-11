package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdvancePaymentRequest {
    private Long subContractorId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String notes;
}
