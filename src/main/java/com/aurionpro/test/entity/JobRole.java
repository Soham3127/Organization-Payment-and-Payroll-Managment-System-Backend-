package com.aurionpro.test.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(
    name = "job_roles",
    uniqueConstraints = @UniqueConstraint(columnNames = {"role_name", "dept_id"})
)
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class JobRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jobRoleId;

    private String roleName; 

    private Double basicSalary;
    private Double hra;
    private Double da;
    private Double pf;
    private Double allowances;

    @ManyToOne
    @JoinColumn(name = "dept_id")
    private Department department;

    @OneToMany(mappedBy = "jobRole", cascade = CascadeType.ALL)
    private List<Employee> employees;
}
