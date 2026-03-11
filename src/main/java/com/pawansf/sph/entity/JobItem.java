package com.pawansf.sph.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_item_id", nullable = false)
    private CompanyItem companyItem;

    @Column(nullable = false)
    private int quantity;

    @OneToMany(mappedBy = "jobItem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<JobItemAssignment> assignments = new ArrayList<>();
}
