package com.pawansf.sph.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobItemDto {
    private Long companyItemId;
    private int quantity;
}
