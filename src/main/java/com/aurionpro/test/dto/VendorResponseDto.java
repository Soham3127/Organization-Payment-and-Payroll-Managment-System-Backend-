package com.aurionpro.test.dto;

import com.aurionpro.test.entity.PStatus;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendorResponseDto {
    private Long vendorId;
    private String vendorName;
    private String vendorEmail;
    private String serviceType;
    private PStatus statuss;
    private String password;
    private Long organizationId;
}
