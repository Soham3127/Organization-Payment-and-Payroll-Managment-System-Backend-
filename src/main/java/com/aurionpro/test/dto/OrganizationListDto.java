package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationListDto {
    private Long orgId;
    private String orgname; // Use the name from the Organization entity
}