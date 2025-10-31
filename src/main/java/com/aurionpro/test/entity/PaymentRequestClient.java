package com.aurionpro.test.entity;


import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payment_requests_client")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRequestClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentRequestId;

    private Double amount;

    @Enumerated(EnumType.STRING)
    private PStatus status; // PENDING, APPROVED, REJECTED

    private LocalDateTime requestDate;

    
    private String remarks;
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private ProjectRequest projectRequest;
}
