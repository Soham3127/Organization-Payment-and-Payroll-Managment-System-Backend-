
package com.aurionpro.test.controller;


import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.ApprovalResponse;
import com.aurionpro.test.dto.OrganizationListDto;
import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.dto.PendingEmployeeResponse;
import com.aurionpro.test.dto.PendingOrganizationResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PayrollBatch;
import com.aurionpro.test.mapper.PayrollMapper;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PayrollBatchRepository;
import com.aurionpro.test.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")

@RequiredArgsConstructor
	
public class AdminController {
	
	private final PayrollBatchRepository payrollBatchRepository;
	private final PayrollMapper payrollMapper;
	private final OrganizationRepository organizationRepository;
	private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    private final AdminService adminService;
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @GetMapping("/organizations/pending")
    public ResponseEntity<?> getPendingOrgs() {
        List<PendingOrganizationResponse> response = adminService.getPendingOrganizations();
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @PutMapping("/organizations/{orgId}/approve")
    public ResponseEntity<?> approveOrg(@PathVariable Long orgId) {
        ApprovalResponse response = adminService.apporveOrganization(orgId);
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @PutMapping("/organizations/{orgId}/reject")
    public ResponseEntity<?> rejectOrg(@PathVariable Long orgId) {
        ApprovalResponse response = adminService.rejectOrganization(orgId);
        return ResponseEntity.ok(response);
    }
    
//    @PreAuthorize("hasRole('BANK_ADMIN')")
//    @GetMapping("/employees/pending/{orgId}")
//    public ResponseEntity<?> getPendingEmployees(@PathVariable Long orgId) {
//        List<PendingEmployeeResponse> response = adminService.getPendingEmployees(orgId);
//        return ResponseEntity.ok(response);
//    
    
   
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @GetMapping("/employees/pending/{orgId}")
    public ResponseEntity<?> getPendingEmployees(@PathVariable Long orgId) {
        logger.info("Bank Admin request: Fetching pending employees for Organization ID: {}", orgId);

       
        List<PendingEmployeeResponse> response = adminService.getPendingEmployees(orgId);
        
        logger.info("Found {} pending employee(s) for Org ID: {}", response.size(), orgId);

        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @PutMapping("/employees/{empId}/approve")
    public ResponseEntity<?> approveEmployee(@PathVariable Long empId) {
        ApprovalResponse response = adminService.approveEmployee(empId);
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @PutMapping("/employees/{empId}/reject")
    public ResponseEntity<?> rejectEmployee(@PathVariable Long empId,@RequestParam String reason) {
        ApprovalResponse response = adminService.rejectEmployee(empId,reason);
        return ResponseEntity.ok(response);
    }
    
//    @PreAuthorize("hasRole('BANK_ADMIN')")
//    @GetMapping("/payroll/pending")
//    public ResponseEntity<?> getPendingPayrollBatches() {
//        // 1. Fetch the raw entities from the database
//        List<PayrollBatch> pendingBatches = payrollBatchRepository.findByStatus("INITIATED");
//        
//        // 2. IMPORTANT: Convert each entity to a clean DTO using the mapper
//        List<PayrollBatchResponse> responseDTOs = pendingBatches.stream()
//                .map(payrollMapper::toResponse) // Use the existing mapper
//                .collect(Collectors.toList());
//                
//        // 3. Send the clean list of DTOs to the frontend
//        return ResponseEntity.ok(responseDTOs);
//    }
    
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @GetMapping("/payroll/pending")
    public ResponseEntity<?> getPendingPayrollBatches() {
        logger.info("Bank Admin request: Fetching all PENDING payroll batches.");
        
      
        List<PayrollBatch> pendingBatches = payrollBatchRepository.findByStatus("INITIATED");
        
       
        List<PayrollBatchResponse> responseDTOs = pendingBatches.stream()
                .map(payrollMapper::toResponse) 
                .collect(Collectors.toList());
                
        logger.info("Found {} pending payroll batch(es).", responseDTOs.size());
        
       
        return ResponseEntity.ok(responseDTOs);
    }
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @PutMapping("/payroll/{batchId}/approve")
    public ResponseEntity<?> approveBatch(@PathVariable Long batchId) {
        PayrollBatchResponse response = adminService.approveBatch(batchId);
        return ResponseEntity.ok(response);
    }
    @PreAuthorize("hasRole('BANK_ADMIN')")
    @PutMapping("/payroll/{batchId}/reject")
    public ResponseEntity<?> rejectBatch(@PathVariable Long batchId, @RequestParam String reason) {
        PayrollBatchResponse response = adminService.rejectBatch(batchId,reason);
        return ResponseEntity.ok(response);
    }
    
    

    @PreAuthorize("hasRole('BANK_ADMIN')")
    @GetMapping("/organizations/active")
    public ResponseEntity<?> getActiveOrganizations() {
        logger.info("Bank Admin request: Fetching all ACTIVE organizations.");
        
       
        List<Organization> activeOrgs = organizationRepository.findByStatus("ACTIVE");
     
        List<OrganizationListDto> responseDTOs = activeOrgs.stream()
                .map(org -> new OrganizationListDto(org.getOrgId(), org.getOrgname()))
                .collect(Collectors.toList());
                
        logger.info("Found {} active organization(s).", responseDTOs.size());
        
     
        return ResponseEntity.ok(responseDTOs);
    }
}