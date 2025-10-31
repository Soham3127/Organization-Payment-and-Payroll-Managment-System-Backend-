package com.aurionpro.test.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "monthly_work_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyWorkRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recordId;

    private int month;
    private int year;
    private double totalHoursWorked;

    @ManyToOne
    @JoinColumn(name = "emp_id")
    private Employee employee;
}
