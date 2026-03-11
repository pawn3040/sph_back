package com.pawansf.sph.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {
    private Long id;
    private String siteName;
    private String description;
    private String client;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String createdByName;
    private List<JobItemResponse> items;
    private String createdAt;
}
