package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.InitiatePayrollRequest;
import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.service.PayrollService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;
    private final OrganizationRepository organizationRepository;

    
    @PostMapping("/initiate")
    @PreAuthorize("hasRole('ORG_ADMIN')")
    public ResponseEntity<?> initiatePayroll(@RequestBody InitiatePayrollRequest request, Principal principal) {
        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not exists"));

        PayrollBatchResponse response = payrollService.initiatePayroll(request, org);
        return ResponseEntity.ok(response);
    }

   
    @GetMapping("/my-batches")
    @PreAuthorize("hasRole('ORG_ADMIN')")
    public ResponseEntity<?> getLoggedInOrgPayrollBatches(Principal principal) {
        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        List<PayrollBatchResponse> response = payrollService.getPayrollBatches(org.getOrgId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-batches/{batchId}")
    @PreAuthorize("hasRole('ORG_ADMIN')")
    public ResponseEntity<?> getLoggedInOrgBatchByBatchId(@PathVariable Long batchId, Principal principal) {
        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        PayrollBatchResponse response = payrollService.getBatchByOrg(batchId, org.getOrgId());
        return ResponseEntity.ok(response);
    }

   
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @GetMapping("/org/{orgId}")
    public ResponseEntity<?> getPayrollBatchesByOrg(@PathVariable Long orgId) {
        List<PayrollBatchResponse> response = payrollService.getPayrollBatches(orgId);
        return ResponseEntity.ok(response);
    }
}
