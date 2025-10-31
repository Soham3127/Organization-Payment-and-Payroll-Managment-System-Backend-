package com.aurionpro.test.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.ApprovalResponse;
import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.dto.PendingEmployeeResponse;
import com.aurionpro.test.dto.PendingOrganizationResponse;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PayrollBatchRepository;
import com.aurionpro.test.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final OrganizationRepository organizationRepository;
    private final EmployeeRepository employeeRepository;
    private final PayrollBatchRepository payrollBatchRepository;
    private final PayrollService payrollService; // Inject PayrollService
    private final UserRepository userRepository;
    private final EmailService emailService;

    // --- Organizations ---
    @Override
    public List<PendingOrganizationResponse> getPendingOrganizations() {
        List<Organization> orgs = organizationRepository.findByStatus("UNDER_PROCESS");
        return orgs.stream()
                .map(org -> PendingOrganizationResponse.builder()
                        .orgId(org.getOrgId())
                        .name(org.getOrgname())
                        .email(org.getUser().getEmail())
                        .status(org.getStatus())
                        .kycUrl(org.getKycDocumentUrl())
                        .build())
                .collect(Collectors.toList());
    }

//    // --- Employees ---
//    @Override
//    public List<PendingEmployeeResponse> getPendingEmployees(Long orgId) {
//        List<Employee> emps = employeeRepository.findByOrganizationOrgIdAndStatus(orgId, "PENDING");
//        return emps.stream()
//                .map(emp -> PendingEmployeeResponse.builder()
//                        .empId(emp.getEmpId())
//                        .name(emp.getName())
//                        .email(emp.getUser().getEmail())
//                        .status(emp.getStatus())
//                        .kycUrl(emp.getKycDocumentUrl())
//                        .build())
//                .collect(Collectors.toList());
//    }
    @Override
    public List<PendingEmployeeResponse> getPendingEmployees(Long orgId) {
   
        List<Employee> emps = employeeRepository.findByOrganizationOrgIdAndStatus(orgId, "PENDING");
        
    
        return emps.stream()
                .map(emp -> PendingEmployeeResponse.builder()
                        .empId(emp.getEmpId())
                        .name(emp.getName())
                        .email(emp.getUser().getEmail()) 
                        .status(emp.getStatus())
                        .kycUrl(emp.getKycDocumentUrl())
                        .build())
                .collect(Collectors.toList());
    }
    @Override
    public ApprovalResponse apporveOrganization(Long orgId) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFound("Organization Not Found"));

        org.setStatus("ACTIVE");
        organizationRepository.save(org);

       
        String subject = "Organization Approved";
        String body = "Dear " + org.getOrgname() + ",\n\n" +
                "Your organization registration has been approved successfully.\n\n" +
                "Status: ACTIVE\n" +
                "You can now access all organization services.\n\n" +
                "Regards,\nAdmin Team";
        emailService.sendSimpleEmail(org.getUser().getEmail(), subject, body);

        return ApprovalResponse.builder()
                .id(org.getOrgId())
                .name(org.getOrgname())
                .status(org.getStatus())
                .build();
    }

    @Override
    public ApprovalResponse rejectOrganization(Long orgId) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFound("Organization Not Found"));

        org.setStatus("REJECTED");
        organizationRepository.save(org);

       
        String subject = "Organization Rejected";
        String body = "Dear " + org.getOrgname() + ",\n\n" +
                "We regret to inform you that your organization registration has been rejected.\n\n" +
                "Status: REJECTED\n" +
                "Please contact support for more information.\n\n" +
                "Regards,\nAdmin Team";
        emailService.sendSimpleEmail(org.getUser().getEmail(), subject, body);

        return ApprovalResponse.builder()
                .id(org.getOrgId())
                .name(org.getOrgname())
                .status(org.getStatus())
                .build();
    }
  

    @Override
    
    public ApprovalResponse approveEmployee(Long empId) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFound("Employee not Found"));

        emp.setStatus("ACTIVE");

        if (emp.getAccountNumber() == null || emp.getAccountNumber().isEmpty()) {
            String accNumber = "ACC" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            emp.setAccountNumber(accNumber);
        }

        employeeRepository.save(emp);
        User user = emp.getUser();
        user.setStatus("ACTIVE");
        userRepository.save(user);

       
        String subject = "Employee Approved";
        String body = "Dear " + emp.getName() + ",\n\n" +
                "Congratulations! Your employment registration has been approved.\n\n" +
                "Status: ACTIVE\n" +
                "Account Number: " + emp.getAccountNumber() + "\n\n" +
                "Regards,\nAdmin Team";
        emailService.sendSimpleEmail(emp.getUser().getEmail(), subject, body);

        return ApprovalResponse.builder()
                .id(emp.getEmpId())
                .name(emp.getName())
                .status(emp.getStatus())
                .accountNumber(emp.getAccountNumber())
                .build();
    }

    @Override
    public ApprovalResponse rejectEmployee(Long empId,String reason) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFound("Employee not Found"));

        emp.setStatus("REJECTED");
        emp.setAccountNumber(null);
        emp.setRemarks(reason);
        employeeRepository.save(emp);

      
        String subject = "Employee Registration Rejected";
        String body = "Dear " + emp.getName() + ",\n\n" +
                "We regret to inform you that your registration has been rejected.\n\n" +
                "Status: REJECTED\n" +
                "Please contact HR or Admin for clarification.\n\n" +
                "Regards,\nAdmin Team";
        emailService.sendSimpleEmail(emp.getUser().getEmail(), subject, body);

        return ApprovalResponse.builder()
                .id(emp.getEmpId())
                .name(emp.getName())
                .status(emp.getStatus())
                .accountNumber(emp.getAccountNumber())
                .build();
    }


 
    @Override
    public PayrollBatchResponse approveBatch(Long batchId) {
     
        return payrollService.approveBatch(batchId);
    }

    @Override
    public PayrollBatchResponse rejectBatch(Long batchId, String reason) {
       
        return payrollService.rejectBatch(batchId,reason);
    }
}
