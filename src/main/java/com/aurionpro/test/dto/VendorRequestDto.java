package com.aurionpro.test.dto;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendorRequestDto {
    private String vendorName;
    private String vendorEmail;
    private String password;      // for creating the user
    private String serviceType;   // optional
    private Long organizationId;  // required to link to organizatio
}
