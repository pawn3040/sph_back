package com.pawansf.sph.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyProgressResponse {
    private Long id;
    private LocalDate date;
    private int quantityCompleted;
    private String notes;
}
