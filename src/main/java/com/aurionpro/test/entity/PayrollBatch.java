package com.aurionpro.test.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "payroll_batches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long batchId;

    private int year;
    private int month;
    private int batchNumber;

    private String status;
    private LocalDate createdDate;
private String remarks;
    @ManyToOne
    @JoinColumn(name = "org_id")
    private Organization organization;

    @OneToMany(mappedBy = "payrollBatch", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    // THE FIX: Initialize the list directly.
    private List<PaymentRecord> payments = new ArrayList<>(); 
}
