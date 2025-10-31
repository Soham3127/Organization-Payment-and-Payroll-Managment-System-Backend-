package com.aurionpro.test.dto;

import com.aurionpro.test.entity.PStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseVendorDto {
    private Long paymentId;
    private Double amount;
    private String purpose;
    private PStatus statuss; // PENDING, APPROVED, REJECTED
    private Long vendorId;
    private Long organizationId;
    private String reason;
}
