package com.pawansf.sph.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "daily_progress")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_item_assignment_id", nullable = false)
    private JobItemAssignment jobItemAssignment;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private int quantityCompleted;

    private String notes;
}
