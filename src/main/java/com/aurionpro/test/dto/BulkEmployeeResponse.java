package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BulkEmployeeResponse {
	 private Long empId;
	  private String name;
	  private String status;
	  private String reason;
}
