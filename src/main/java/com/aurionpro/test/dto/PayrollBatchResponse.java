package com.aurionpro.test.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollBatchResponse {
private Long batchId;
private int year;
private int month;
private int batchNumber;
private String status;
private String remarks; 

private List<ProcessedEmployeeResponse> processedEmployees;
private List<SkippedEmployeeResponse> skippedEmployees;
}
