package com.aurionpro.test.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.MonthlyWorkRecordRequest;
import com.aurionpro.test.dto.MonthlyWorkRecordResponse;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.service.WorkRecordService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/work-records")
@RequiredArgsConstructor
public class WorkRecordController {

    private final WorkRecordService workRecordService;
    private final EmployeeRepository employeeRepository;
    private final OrganizationRepository organizationRepository;

    @PostMapping("/mark")
    @PreAuthorize("hasRole('ORG_ADMIN')") 
    public ResponseEntity<?> markMonthlyHours(
            @RequestBody MonthlyWorkRecordRequest request,
            Principal principal) {

        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not exists"));

      
        Employee emp = employeeRepository.findById(request.getEmpId())
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

       
        if (!emp.getOrganization().getOrgId().equals(org.getOrgId())) {
            return ResponseEntity.status(403).body("You are not authorized to mark attendance for this employee");
        }

        MonthlyWorkRecordResponse response = workRecordService.markMonthlyHours(request);
        return ResponseEntity.ok(response);
    }
}
