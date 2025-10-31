package com.aurionpro.test.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payment_requests_vendor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestVendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private Double amount;
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20) 
    private PStatus status; // PENDING, APPROVED, REJECTED
    
    private String purpose;
    
    private String reason;

    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization; // org sending payment

    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;
}
