package com.aurionpro.test.dto;


import java.time.LocalDateTime;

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
public class PaymentRequestClientResponse {
    private Long paymentRequestId;
    private Double amount;
    private PStatus status;
    private LocalDateTime requestDate;
    private String clientName;
    private String organizationName;
    private String projectTitle;
    private String remarks; 
}
