package com.aurionpro.test.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectVendorRequestDto {
    private String projectName;
    private String description;

    private Long vendorId; 
}
