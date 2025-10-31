package com.aurionpro.test.entity;



import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "kyc_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KycRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long kycId;

    private String documentUrl; 
    private String status;
    private String remarks;

    @ManyToOne
    @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "emp_id")
    private Employee employee;
}
