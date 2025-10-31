package com.aurionpro.test.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestVendorDto {
    private Double amount;
    private String purpose; // Optional - project or milestone
}
