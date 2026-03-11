package com.pawansf.sph.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_item_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobItemAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_item_id", nullable = false)
    private JobItem jobItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_contractor_id", nullable = false)
    private SubContractor subContractor;

    @Column(nullable = false)
    private int assignedQuantity;

    @Column(nullable = false)
    @Builder.Default
    private int completedQuantity = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AssignmentStatus status = AssignmentStatus.IN_PROGRESS;

    private LocalDate assignedDate;

    private LocalDate completedDate;

    @OneToMany(mappedBy = "jobItemAssignment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DailyProgress> dailyProgressList = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum AssignmentStatus {
        IN_PROGRESS, COMPLETED
    }
}
