package com.pawansf.sph.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubBillItemDto {
    private String itemName;
    private int quantity;
    private BigDecimal amountPerItem;
    private BigDecimal totalAmount;
}
