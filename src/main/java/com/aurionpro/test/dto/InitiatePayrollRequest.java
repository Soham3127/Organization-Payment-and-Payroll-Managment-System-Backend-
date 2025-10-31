package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InitiatePayrollRequest {
	// private Long orgId;  
private int year;
private int month;
private int batchNumber;

}
