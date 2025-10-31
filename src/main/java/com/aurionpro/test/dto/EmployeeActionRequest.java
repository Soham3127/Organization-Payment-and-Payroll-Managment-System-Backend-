package com.aurionpro.test.dto;

import lombok.Data;

@Data
public class EmployeeActionRequest {
    private Long empId;
    private String action; 
}
