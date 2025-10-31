package com.aurionpro.test.dto;


import com.aurionpro.test.entity.PStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientResponse {
    private Long clientId;
    private String clientName;
    private String email;
    private String contactNumber;
    private String companyName;
    private String organizationName;
    private PStatus statuss;
    private Long organizationId;
   private String password; 
}
