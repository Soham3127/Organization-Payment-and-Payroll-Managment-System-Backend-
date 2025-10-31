package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.GrievanceRequest;
import com.aurionpro.test.dto.GrievanceResponse;
import com.aurionpro.test.dto.ResolveGrievanceRequest;
import com.aurionpro.test.dto.ResolveGrievanceResponse;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.SalarySlipGrievance;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.service.EmailService;
import com.aurionpro.test.service.SalarySlipGrievanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/grievances")
public class SalarySlipGrievanceController {

    private final SalarySlipGrievanceService grievanceService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final OrganizationRepository organizationRepository;
    private final EmailService emailService;

    // EMPLOYEE: raise grievance
    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/raise")
    public GrievanceResponse raiseGrievance(Principal principal, @RequestBody GrievanceRequest request) {
        String email = principal.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found"));
        Employee employee = employeeRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        SalarySlipGrievance grievance = grievanceService.raiseGrievance(
                employee,
                request.getMonth(),
                request.getYear(),
                request.getMessage()
        );

        return new GrievanceResponse(
                grievance.getGrievanceId(),
                grievance.getEmployee().getName(),
                grievance.getMonth(),
                grievance.getYear(),
                grievance.getMessage(),
                grievance.getStatus(),
                grievance.getRemark()
        );
    }

    // ORG_ADMIN: view all grievances
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/all")
    public List<GrievanceResponse> getAllGrievances(Principal principal) {
        String email = principal.getName();
        Organization admin = organizationRepository.findByOrgemail(email)
                .orElseThrow(() -> new ResourceNotFound("Admin not found"));

        return grievanceService.getGrievancesByOrganization(admin.getOrgId())
                .stream()
                .map(g -> new GrievanceResponse(
                        g.getGrievanceId(),
                        g.getEmployee().getName(),
                        g.getMonth(),
                        g.getYear(),
                        g.getMessage(),
                        g.getStatus(),
                        g.getRemark()
                ))
                .collect(Collectors.toList());
    }

    // ORG_ADMIN: resolve grievance (only for their own org)
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @PutMapping("/resolve/{grievanceId}")
    public ResolveGrievanceResponse resolveGrievance(
            Principal principal,
            @PathVariable Long grievanceId,
            @RequestBody ResolveGrievanceRequest request
    ) {
        String adminEmail = principal.getName();
        Organization adminOrg = organizationRepository.findByOrgemail(adminEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        SalarySlipGrievance grievance = grievanceService.resolveGrievance(
                grievanceId,
                request.getStatus(),
                request.getRemark()
        );

        if (!grievance.getEmployee().getOrganization().getOrgId().equals(adminOrg.getOrgId())) {
            throw new ResourceNotFound("You can only resolve grievances for your organization");
        }

        // Send email notification to employee
        String empEmail = grievance.getEmployee().getUser().getEmail();
        String subject = "Update on Your Salary Slip Grievance #" + grievance.getGrievanceId();
        String body = String.format(
                "Dear %s,\n\nYour grievance for salary slip (%d/%d) has been %s.\n\nRemark: %s\n\nRegards,\nHR Department",
                grievance.getEmployee().getName(),
                grievance.getMonth(),
                grievance.getYear(),
                grievance.getStatus(),
                grievance.getRemark() != null ? grievance.getRemark() : "No remarks"
        );
        emailService.sendSimpleEmail(empEmail, subject, body);

        return new ResolveGrievanceResponse(
                grievance.getGrievanceId(),
                grievance.getEmployee().getName(),
                grievance.getStatus(),
                grievance.getRemark()
        );
    }

    // EMPLOYEE: view own grievances
    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/my")
    public List<GrievanceResponse> getMyGrievances(Principal principal) {
        String email = principal.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found"));
        Employee employee = employeeRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        return grievanceService.getGrievancesByEmployee(employee.getEmpId())
                .stream()
                .map(g -> new GrievanceResponse(
                        g.getGrievanceId(),
                        g.getEmployee().getName(),
                        g.getMonth(),
                        g.getYear(),
                        g.getMessage(),
                        g.getStatus(),
                        g.getRemark()
                ))
                .collect(Collectors.toList());
    }
}
