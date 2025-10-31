package com.aurionpro.test.dto;

import lombok.Data;

@Data
public class GrievanceRequest {
    private int month;
    private int year;
    private String message;
}
