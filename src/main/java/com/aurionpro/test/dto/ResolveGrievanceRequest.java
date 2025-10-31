package com.aurionpro.test.dto;

import com.aurionpro.test.entity.GrievanceStatus;

import lombok.Data;

@Data
public class ResolveGrievanceRequest {
    private GrievanceStatus status;  // APPROVED or REJECTED
    private String remark;
}
