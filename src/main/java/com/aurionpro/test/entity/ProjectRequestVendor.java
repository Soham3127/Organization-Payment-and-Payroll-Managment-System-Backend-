package com.aurionpro.test.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "project_requests_vendor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRequestVendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    private String projectName;
    private String description;

    @Enumerated(EnumType.STRING)
    private PStatus status; // REQUESTED, ACCEPTED, COST_SENT, etc.

    private Double quotedAmount; // filled by vendor later

    @ManyToOne
    @JoinColumn(name = "organization_id")
    private Organization organization; // client organization that requested

    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;
}
