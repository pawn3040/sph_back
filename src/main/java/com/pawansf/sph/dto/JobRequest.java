package com.pawansf.sph.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequest {
    private String siteName;
    private String description;
    private String client;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<JobItemDto> items;
}
