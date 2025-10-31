//package com.aurionpro.test.controller;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.security.Principal;
//
//import org.springframework.core.io.InputStreamResource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.aurionpro.test.config.PdfGenerator;
//import com.aurionpro.test.entity.Employee;
//import com.aurionpro.test.entity.Organization;
//import com.aurionpro.test.entity.PaymentRecord;
//import com.aurionpro.test.entity.User;
//import com.aurionpro.test.exception.ResourceNotFound;
//import com.aurionpro.test.repository.EmployeeRepository;
//import com.aurionpro.test.repository.OrganizationRepository;
//import com.aurionpro.test.repository.PaymentRecordRepository;
//import com.aurionpro.test.repository.UserRepository;
//import com.aurionpro.test.service.EmailService;
//
//import lombok.RequiredArgsConstructor;
//
//@RestController
//@RequiredArgsConstructor
//public class SalarySlipLocalController {
//
//    private final EmployeeRepository employeeRepository;
//    private final PaymentRecordRepository paymentRecordRepository;
//    private final OrganizationRepository organizationRepository;
//    private final UserRepository userRepository;
//    private final EmailService emailService;
//
//    // 🔹 ORG_ADMIN — Get salary slip for an employee for a particular month/year
//    @PreAuthorize("hasRole('ORG_ADMIN')")
//    @GetMapping("/api/slips/local/{empId}/{month}/{year}")
//    public ResponseEntity<?> getSalarySlipForEmployee(
//            @PathVariable Long empId,
//            @PathVariable int month,
//            @PathVariable int year,
//            Principal principal
//    ) throws IOException {
//
//        String orgEmail = principal.getName();
//        Organization org = organizationRepository.findByOrgemail(orgEmail)
//                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
//
//        Employee emp = employeeRepository.findById(empId)
//                .orElseThrow(() -> new ResourceNotFound("Employee not found"));
//
//        if (!emp.getOrganization().getOrgId().equals(org.getOrgId())) {
//            return ResponseEntity.status(403).body("Employee not part of your organization");
//        }
//
//        PaymentRecord payment = paymentRecordRepository
//                .findByEmployee_EmpIdAndMonthAndYearAndStatus(empId, month, year, "SUCCESS")
//                .orElseThrow(() -> new ResourceNotFound("Salary slip not found for the given month/year"));
//
//        String filePath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips_local");
//        File pdfFile = new File(filePath);
//
//        if (!pdfFile.exists()) {
//            throw new ResourceNotFound("Salary slip file not found");
//        }
//
//        InputStreamResource resource = new InputStreamResource(new FileInputStream(pdfFile));
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + pdfFile.getName());
//        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
//        headers.add(HttpHeaders.PRAGMA, "no-cache");
//        headers.add(HttpHeaders.EXPIRES, "0");
//
//        return ResponseEntity.ok()
//                .headers(headers)
//                .contentLength(pdfFile.length())
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(resource);
//    }
//
//    // 🔹 EMPLOYEE — Get own salary slip for a particular month/year
//    @PreAuthorize("hasRole('EMPLOYEE')")
//    @GetMapping("/api/slips/my-slip/{month}/{year}")
//    public ResponseEntity<?> getMySalarySlip(
//            @PathVariable int month,
//            @PathVariable int year,
//            Principal principal
//    ) throws IOException {
//
//        String userEmail = principal.getName();
//        User user = userRepository.findByEmail(userEmail)
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        Employee emp = employeeRepository.findByUser(user)
//                .orElseThrow(() -> new ResourceNotFound("Employee not found"));
//
//        PaymentRecord payment = paymentRecordRepository
//                .findByEmployee_EmpIdAndMonthAndYearAndStatus(emp.getEmpId(), month, year, "SUCCESS")
//                .orElseThrow(() -> new ResourceNotFound("Salary slip not found for the given month/year"));
//
//        String filePath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips_local");
//        File pdfFile = new File(filePath);
//
//        if (!pdfFile.exists()) {
//            throw new ResourceNotFound("Salary slip file not found");
//        }
//
//        // Send email with PDF attachment
//        emailService.sendEmailWithAttachment(
//            userEmail,
//            "Your Salary Slip for " + month + "/" + year,
//            "Dear " + emp.getName() + ",\n\nPlease find attached your salary slip.\n\nRegards,\nHR Team",
//            filePath
//        );
//
//        InputStreamResource resource = new InputStreamResource(new FileInputStream(pdfFile));
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + pdfFile.getName());
//        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
//        headers.add(HttpHeaders.PRAGMA, "no-cache");
//        headers.add(HttpHeaders.EXPIRES, "0");
//
//        return ResponseEntity.ok()
//                .headers(headers)
//                .contentLength(pdfFile.length())
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(resource);
//    }
//}
package com.aurionpro.test.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.Principal;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.config.PdfGenerator;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PaymentRecord;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PaymentRecordRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.service.EmailService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class SalarySlipLocalController {

    private final EmployeeRepository employeeRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

  
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/api/slips/local/{empId}/{month}/{year}")
    public ResponseEntity<?> getSalarySlipForEmployee(
            @PathVariable Long empId,
            @PathVariable int month,
            @PathVariable int year,
            Principal principal
    ) throws IOException {

        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        if (!emp.getOrganization().getOrgId().equals(org.getOrgId())) {
            return ResponseEntity.status(403).body("Employee not part of your organization");
        }

       
        PaymentRecord payment = paymentRecordRepository
                .findByEmployee_EmpIdAndMonthAndYearAndStatusAndPayrollBatch_Status(empId, month, year, "SUCCESS", "APPROVED")
                .orElseThrow(() -> new ResourceNotFound("A valid, approved salary slip was not found for the given month/year."));

        String filePath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips_local");
        File pdfFile = new File(filePath);

        if (!pdfFile.exists()) {
            throw new ResourceNotFound("Salary slip file not found");
        }

        InputStreamResource resource = new InputStreamResource(new FileInputStream(pdfFile));

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + pdfFile.getName());
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(pdfFile.length())
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

    
    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/api/slips/my-slip/{month}/{year}")
    public ResponseEntity<?> getMySalarySlip(
            @PathVariable int month,
            @PathVariable int year,
            Principal principal
    ) throws IOException {

        String userEmail = principal.getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        Employee emp = employeeRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

      
        PaymentRecord payment = paymentRecordRepository
                .findByEmployee_EmpIdAndMonthAndYearAndStatusAndPayrollBatch_Status(emp.getEmpId(), month, year, "SUCCESS", "APPROVED")
                .orElseThrow(() -> new ResourceNotFound("A valid, approved salary slip was not found for the given month/year."));

        String filePath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips_local");
        File pdfFile = new File(filePath);

        if (!pdfFile.exists()) {
            throw new ResourceNotFound("Salary slip file not found");
        }

       
        emailService.sendEmailWithAttachment(
            userEmail,
            "Your Salary Slip for " + month + "/" + year,
            "Dear " + emp.getName() + ",\n\nPlease find attached your salary slip.\n\nRegards,\nHR Team",
            filePath
        );

        InputStreamResource resource = new InputStreamResource(new FileInputStream(pdfFile));
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + pdfFile.getName());
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(pdfFile.length())
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
}