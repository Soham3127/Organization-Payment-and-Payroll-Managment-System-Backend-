package com.aurionpro.test.dto;

import lombok.Data;

@Data
public class OrganizationActionRequest {
    private Long orgId;
    private String action; // "APPROVE" or "REJECT"
}
