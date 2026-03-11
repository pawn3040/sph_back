package com.pawansf.sph.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentResponse {
    private Long id;
    private Long subContractorId;
    private String subContractorName;
    private int assignedQuantity;
    private int completedQuantity;
    private String status;
    private LocalDate assignedDate;
    private LocalDate completedDate;
    private List<DailyProgressResponse> progressList;
}
