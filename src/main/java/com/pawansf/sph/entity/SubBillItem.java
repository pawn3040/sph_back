package com.pawansf.sph.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sub_bill_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubBillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_bill_id", nullable = false)
    private SubBill subBill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_item_assignment_id", nullable = false)
    private JobItemAssignment jobItemAssignment;

    private String siteName;

    private String itemName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPerItem;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;
}
