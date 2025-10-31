package com.aurionpro.test.entity;

import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long empId;

    private String name;
    private String kycDocumentUrl; 
    private String status;
    private String accountNumber;
    private String remarks; 

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true) 
    @JoinColumn(name = "user_id") // unique=true might be on the DB but not needed here
    private User user;

    @ManyToOne
    @JoinColumn(name = "dept_id") // nullable=false should be managed by DB schema
    private Department department;

    @ManyToOne
    @JoinColumn(name = "job_role_id")
    private JobRole jobRole;

    @ManyToOne
    @JoinColumn(name = "org_id")
    private Organization organization;
    
    // THE REVERT: We are removing the @OneToMany mappings for cascading.
    // While they are correct JPA, they are clearly causing a side-effect with your
    // specific Hibernate session configuration.
    
    // This mapping is still needed if you ever fetch slips from an employee object directly.
    // Let's keep it but REMOVE the cascade.
    @OneToMany(mappedBy = "employee")
    private List<SalarySlip> salarySlips;
}