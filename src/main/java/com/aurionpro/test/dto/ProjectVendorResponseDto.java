package com.aurionpro.test.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectVendorResponseDto {
    private Long projectId;
    private String projectName;
    private String description;
 //   private Double amount;
    private String status;
    private String organizationName;
    private String vendorName;
    private Long vendorId;
}
