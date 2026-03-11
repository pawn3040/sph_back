package com.pawansf.sph.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceType resource;

    @Column(nullable = false)
    private boolean canAdd;

    @Column(nullable = false)
    private boolean canShow;

    @Column(nullable = false)
    private boolean canEdit;

    @Column(nullable = false)
    private boolean canDelete;

    public enum ResourceType {
        USERS, JOBS, SUB_CONTRACTORS, ITEMS, SUB_BILL
    }
}
