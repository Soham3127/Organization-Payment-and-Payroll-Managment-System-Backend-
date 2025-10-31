package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyWorkRecordResponse {
    private Long recordId;
    private int month;
    private int year;
    private double totalHoursWorked;
    private Long empId;
    private String empName;
    private String empStatus;
    private String accountNumber;
}
