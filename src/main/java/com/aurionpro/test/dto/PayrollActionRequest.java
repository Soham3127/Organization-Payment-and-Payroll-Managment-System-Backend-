package com.aurionpro.test.dto;

import lombok.Data;

@Data
public class PayrollActionRequest {
    private Long batchId;
    private String action; // "APPROVE" or "REJECT"
}
