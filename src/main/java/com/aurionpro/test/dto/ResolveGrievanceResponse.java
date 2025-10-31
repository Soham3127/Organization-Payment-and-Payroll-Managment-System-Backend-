package com.aurionpro.test.dto;

import com.aurionpro.test.entity.GrievanceStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResolveGrievanceResponse {
    private Long grievanceId;
    private String employeeName;
    private GrievanceStatus status;
    private String remark;
}
