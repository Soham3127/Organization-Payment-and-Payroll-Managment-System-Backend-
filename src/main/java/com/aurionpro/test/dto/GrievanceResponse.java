package com.aurionpro.test.dto;

import com.aurionpro.test.entity.GrievanceStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GrievanceResponse {
    private Long grievanceId;
    private String employeeName;
    private int month;
    private int year;
    private String message;
    private GrievanceStatus status;
    private String remark;
}
