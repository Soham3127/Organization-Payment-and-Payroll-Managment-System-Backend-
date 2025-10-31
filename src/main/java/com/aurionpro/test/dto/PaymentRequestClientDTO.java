package com.aurionpro.test.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestClientDTO {
    private Double amount;
    private Long clientId;
  //  private Long organizationId;
    private Long projectId;
}
