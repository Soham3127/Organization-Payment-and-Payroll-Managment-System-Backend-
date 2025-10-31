package com.aurionpro.test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterOrganizationResponse {
private Long orgId;
private String orgname;
private String email;
private String status;
private String token;
}
