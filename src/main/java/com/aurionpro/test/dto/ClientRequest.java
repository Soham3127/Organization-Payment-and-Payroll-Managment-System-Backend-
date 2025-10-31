package com.aurionpro.test.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientRequest {
    private String clientName;
    private String email;
    private String contactNumber;
    private String companyName;
    private Long organizationId; 
    private String password;
}
