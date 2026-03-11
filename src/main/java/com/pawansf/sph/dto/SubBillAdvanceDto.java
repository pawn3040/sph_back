package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubBillAdvanceDto {
    private LocalDate paymentDate;
    private BigDecimal amount;
}
