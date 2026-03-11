package com.pawansf.sph.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyProgressRequest {
    private LocalDate date;
    private int quantityCompleted;
    private String notes;
}
