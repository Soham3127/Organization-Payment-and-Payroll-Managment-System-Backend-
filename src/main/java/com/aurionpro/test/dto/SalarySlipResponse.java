package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalarySlipResponse {
    private Long slipId;
    private Long empId;
    private int month;
    private int year;
    private String pdfUrl;
    private String status;
}
