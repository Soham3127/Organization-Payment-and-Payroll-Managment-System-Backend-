package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobRoleResponse {
private Long roleId;
private Long deptId;
private String name;
private Double basicSalary;
private Double hra;
private Double da;
private Double pf;
private Double allowances;
}
