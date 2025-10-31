package com.aurionpro.test.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "salary_slips")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalarySlip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long slipId;

    private int month;
    private int year;
    private String pdfUrl; 
    @ManyToOne
    @JoinColumn(name = "emp_id")
    private Employee employee;
}
