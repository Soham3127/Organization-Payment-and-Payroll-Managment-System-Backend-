package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateJobRoleRequest {
private String deptName;
private String name;
private Double basicSalary;
private Double hra;
private Double da;
private Double pf;
private Double allowances;
//private Long orgId;
}
