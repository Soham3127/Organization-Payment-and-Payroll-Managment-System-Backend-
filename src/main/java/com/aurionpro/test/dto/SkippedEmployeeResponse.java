package com.aurionpro.test.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SkippedEmployeeResponse {
    private Long empId;
    private String name;
    private String reason;
    private String kycDocumentUrl; // optional: show KYC
}
