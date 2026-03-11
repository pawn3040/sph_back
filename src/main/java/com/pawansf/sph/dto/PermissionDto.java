package com.pawansf.sph.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionDto {
    private String resource; // USERS, JOBS, SUB_CONTRACTORS, ITEMS, SUB_BILL
    private boolean canAdd;
    private boolean canShow;
    private boolean canEdit;
    private boolean canDelete;
}
