package com.aurionpro.test.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessedEmployeeResponse {
    private Long empId;
    private String name;
    private Double netSalary;
    private String kycDocumentUrl; // added to show KYC in Postman
}
