//package com.aurionpro.test.controller;
//
//import java.security.Principal;
//import java.util.List;
//import java.util.Map;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.aurionpro.test.dto.EmployeeResponse;
//import com.aurionpro.test.entity.Organization;
//import com.aurionpro.test.exception.ResourceNotFound;
//import com.aurionpro.test.repository.OrganizationRepository;
//import com.aurionpro.test.service.EmployeeService;
//
//import lombok.RequiredArgsConstructor;
//
//@RestController
//@RequestMapping("/api/employees")
//@RequiredArgsConstructor
//public class EmployeeController {
//
//    private final EmployeeService employeeService;
//    private final OrganizationRepository organizationRepository;
//    @PostMapping
//    public ResponseEntity<EmployeeResponse> createEmployee(@RequestParam String name,
//                                            @RequestParam String email,
//                                            @RequestParam String password,
//                                           // @RequestParam Long orgId,
//                                            @RequestParam String deptName,
//                                            @RequestParam String roleName,
//                                            @RequestParam MultipartFile kycDoc,Principal principal) {
//    	
//    	 String orgemail= principal.getName();
//         Organization org =organizationRepository.findByOrgemail(orgemail).orElseThrow(()-> new ResourceNotFound("Org not exsists"));
//        
//        EmployeeResponse response = employeeService.createEmployee(name, email, password, deptName, roleName, kycDoc,org);
//        return ResponseEntity.ok(response);
//    }
//
//
//
////    @PostMapping("/bulk")
////    public ResponseEntity<?> uploadBulkEmployees(@RequestParam("csvFile") MultipartFile csvFile,
////                                                 @RequestParam("zipFile") MultipartFile zipFile,
////                                                 @RequestParam("orgId") Long orgId) {
////        List<BulkEmployeeResponse> response = employeeService. bulkUpload(csvFile, zipFile, orgId);
////        return ResponseEntity.ok(Map.of("success", true, "message", "Employees uploaded", "data", response));
////    }
//    
//    @PreAuthorize("hasRole('ORG_ADMIN')")
//    @GetMapping("/my-org")
//    public ResponseEntity<?> getEmployeesForLoggedInOrg(Principal principal) {
//        String orgEmail = principal.getName();
//        Organization org = organizationRepository.findByOrgemail(orgEmail)
//                .orElse(null);
//
//        if (org == null) {
//            return ResponseEntity.status(404)
//                    .body(Map.of("message", "Organization not found or unauthorized."));
//        }
//
//        List<EmployeeResponse> employees = employeeService.getEmployeesByOrg(org.getOrgId());
//
//        if (employees.isEmpty()) {
//            return ResponseEntity.status(404)
//                    .body(Map.of("message", "No employees found for your organization."));
//        }
//
//        return ResponseEntity.ok(employees);
//    }
//
//}
package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping; // Make sure this is imported
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.test.dto.BulkEmployeeResponse;
import com.aurionpro.test.dto.EmployeeResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);
    private final EmployeeService employeeService;
    private final OrganizationRepository organizationRepository;

    @PostMapping
    @PreAuthorize("hasRole('ORG_ADMIN')")
    public ResponseEntity<EmployeeResponse> createEmployee(
       
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("deptName") String deptName,
            @RequestParam("roleName") String roleName,
            @RequestParam("kycDoc") MultipartFile kycDoc,
            Principal principal) {
        
      
        logger.info("Received request to create employee.");
        logger.info("Principal (Org Admin Email): {}", principal.getName());
        logger.info("Employee Name: {}", name);
        logger.info("Employee Email: {}", email);
        logger.info("Department Name: {}", deptName);
        logger.info("Role Name: {}", roleName);
        logger.info("KYC Document Filename: {}", kycDoc.getOriginalFilename());
      
        String orgAdminEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgAdminEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found for current admin user."));
        
        logger.info("Found organization: '{}' (ID: {})", org.getOrgname(), org.getOrgId());

     
        EmployeeResponse response = employeeService.createEmployee(name, email, password, deptName, roleName, kycDoc, org);
        
        return ResponseEntity.ok(response);
    }
    
    
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/my-org")
    public ResponseEntity<?> getEmployeesForLoggedInOrg(Principal principal) {
        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElse(null);

        if (org == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Organization not found or unauthorized."));
        }

        List<EmployeeResponse> employees = employeeService.getEmployeesByOrg(org.getOrgId());

        if (employees.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "No employees found for your organization."));
        }

        return ResponseEntity.ok(employees);
    }
    
    @DeleteMapping("/{empId}")
    @PreAuthorize("hasRole('ORG_ADMIN')")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long empId, Principal principal) {
        logger.info("Controller: Received request to DELETE employee with ID: {}", empId);
        
        
        String orgAdminEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgAdminEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found for current admin user."));

      
        employeeService.deleteEmployee(empId, org);
        
      
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ORG_ADMIN')")
    public ResponseEntity<List<BulkEmployeeResponse>> bulkUploadEmployees(
            @RequestParam("csvFile") MultipartFile csvFile,
            @RequestParam("zipFile") MultipartFile zipFile,
            Principal principal) {

        String orgAdminEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgAdminEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not found for current admin user."));

        List<BulkEmployeeResponse> response = employeeService.bulkUpload(csvFile, zipFile, org);
        return ResponseEntity.ok(response);
    }
}
