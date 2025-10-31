package com.aurionpro.test.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.test.dto.BulkEmployeeResponse;
import com.aurionpro.test.dto.EmployeeResponse;
import com.aurionpro.test.entity.Department;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.JobRole;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PaymentRecord;
import com.aurionpro.test.entity.Role;
import com.aurionpro.test.entity.SalarySlip;
import com.aurionpro.test.entity.SalarySlipGrievance;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.EmployeeMapper;
import com.aurionpro.test.repository.DepartmentRepository;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.JobRoleRepository;
import com.aurionpro.test.repository.MonthlyWorkRecordRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PaymentRecordRepository;
import com.aurionpro.test.repository.RoleRepository;
import com.aurionpro.test.repository.SalarySlipGrievanceRepository;
import com.aurionpro.test.repository.SalarySlipRepository;
import com.aurionpro.test.repository.UserRepository;

import io.jsonwebtoken.io.IOException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;
    private final JobRoleRepository jobRoleRepository;
    private final CloudinaryService cloudinaryService;
    private final EmployeeMapper employeeMapper;
    private final EmailService emailService; 


    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    
private final PaymentRecordRepository paymentRecordRepository;
  private final SalarySlipRepository salarySlipRepository;
  private final SalarySlipGrievanceRepository grievanceRepository;
 private final MonthlyWorkRecordRepository workRecordRepository;
////
//    @Override
//    public EmployeeResponse createEmployee(String name, String email, String password,
//                                           String deptName, String roleName, MultipartFile kycDoc, Organization org) {
//
//        Department department = departmentRepository
//                .findByNameAndOrganizationOrgId(deptName, org.getOrgId())
//                .orElseThrow(() -> new ResourceNotFound("Department not found: " + deptName + " in org " + org.getOrgId()));
//
//        JobRole role = jobRoleRepository
//                .findByRoleNameAndDepartmentDeptId(roleName, department.getDeptId())
//                .orElseThrow(() -> new ResourceNotFound("JobRole not found: " + roleName + " in department " + deptName));
//
//        String kycUrl = cloudinaryService.uploadFile(kycDoc, "employee_kyc_docs");
//
//        // Create and encode User
//        User user = new User();
//        user.setEmail(email);
//        user.setPassword(passwordEncoder.encode(password));  
//        Role empRole = roleRepository.findByRoleName("EMPLOYEE")
//                .orElseThrow(() -> new ResourceNotFound("Role not found: EMPLOYEE"));
//        user.setRoles(Collections.singleton(empRole));
//        user.setStatus("PENDING");  
//        userRepository.save(user);
//
//        // Create Employee
//        Employee employee = Employee.builder()
//                .name(name)
//                .department(department)
//                .jobRole(role)
//                .organization(org)
//                .user(user)
//                .kycDocumentUrl(kycUrl)
//                .status("PENDING")
//                .build();
//
//        employeeRepository.save(employee);
//
//        // ✅ Send Email Notification
//        String subject = "Welcome to " + org.getOrgname() + "!";
//        String message = "Dear " + name + ",\n\n" +
//                "Welcome to " + org.getOrgname() + "!\n" +
//                "Your employee account has been created successfully.\n\n" +
//                "Here are your login credentials:\n" +
//                "Email: " + email + "\n" +
//                "Password: " + password + "\n\n" +
//                "Please keep this information confidential.\n\n" +
//                "Regards,\n" +
//                org.getOrgname() + " HR Team";
//
//        emailService.sendSimpleEmail(email, subject, message);
//
//        return employeeMapper.toEmployeeResponse(employee);
//    }
////    @Override
////  public EmployeeResponse createEmployee(CreateEmployeeRequest request, Long orgId) {
////      if (userRepository.existsByEmail(request.getEmail())) {
////          throw new RuntimeException("Email already exists");
////      }
////
////      Role empRole = roleRepository.findByRoleName("EMPLOYEE")
////              .orElseThrow(() -> new ResourceNotFound("Role not found: EMPLOYEE"));
////
////      User user = User.builder()
////              .email(request.getEmail())
////              .password(passwordEncoder.encode(request.getPassword()))
////              .roles(Collections.singleton(empRole))
////              .status("PENDING") // user account status
////              .build();
////      userRepository.save(user);
////
////      Organization org = organizationRepository.findById(orgId)
////              .orElseThrow(() -> new ResourceNotFound("Organization not found"));
////
////      Employee employee = Employee.builder()
////              .name(request.getName())
////              .organization(org)
////              .user(user)
////              .status("UNDER_PROCESS") // Employee cannot login yet
////              .build();
////      employeeRepository.save(employee);
////
////      return EmployeeResponse.builder()
////              .empId(employee.getEmpId())
////              .name(employee.getName())
////              .email(user.getEmail())
////              .status(employee.getStatus())
////              .kycDocumentUrl(employee.getKycDocumentUrl())
////              .build();
////  }

    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Override
    public EmployeeResponse createEmployee(String name, String email, String password,
                                           String deptName, String roleName, MultipartFile kycDoc, Organization org) {

        logger.info("Service: Looking for Department '{}' in Org ID {}", deptName, org.getOrgId());
        Department department = departmentRepository
                .findByNameAndOrganizationOrgId(deptName, org.getOrgId())
                .orElseThrow(() -> {
                    logger.error("SERVICE FAILED: Department '{}' not found in Org ID {}", deptName, org.getOrgId());
                    return new ResourceNotFound("Department not found: " + deptName + " in your organization.");
                });
        logger.info("Service: Found Department ID: {}", department.getDeptId());

        logger.info("Service: Looking for Role '{}' in Department ID {}", roleName, department.getDeptId());
        JobRole role = jobRoleRepository
                .findByRoleNameAndDepartmentDeptId(roleName, department.getDeptId())
                .orElseThrow(() -> {
                    logger.error("SERVICE FAILED: JobRole '{}' not found in Department ID {}", roleName, department.getDeptId());
                    return new ResourceNotFound("Job Role not found: " + roleName + " in department " + deptName);
                });
        logger.info("Service: Found Role ID: {}", role.getJobRoleId());

        if (userRepository.existsByEmail(email)) {
            logger.error("SERVICE FAILED: Email '{}' already exists.", email);
            throw new RuntimeException("Email already exists"); // Or a more specific exception
        }

        logger.info("Service: Uploading KYC document to Cloudinary...");
        String kycUrl = cloudinaryService.uploadFile(kycDoc, "employee_kyc_docs");
        logger.info("Service: KYC document uploaded to URL: {}", kycUrl);

        // Create and encode User
        logger.info("Service: Creating User entity for {}", email);
        Role empRole = roleRepository.findByRoleName("EMPLOYEE")
                .orElseThrow(() -> new ResourceNotFound("CRITICAL: Role 'EMPLOYEE' not found in database."));
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .roles(Collections.singleton(empRole))
                .status("PENDING") // User cannot log in until approved
                .build();
        userRepository.save(user);
        logger.info("Service: User entity saved with ID: {}", user.getUserId());
//
//        // Create Employee
//        logger.info("Service: Creating Employee entity for {}", name);
//        Employee employee = Employee.builder()
//                .name(name)
//                .department(department)
//                .jobRole(role)
//                .organization(org)
//                .user(user)
//                .kycDocumentUrl(kycUrl)
//                .status("PENDING") // Employee record is pending bank approval
//                .build();
//        employeeRepository.save(employee);
//        logger.info("Service: Employee entity saved with ID: {}", employee.getEmpId());
//        
//        
//        logger.info("Service: User entity saved with ID: {}", user.getUserId());

     // Create Employee
     logger.info("Service: Creating Employee entity for {}", name);
     Employee employee = Employee.builder()
             .name(name)
             .department(department) // <-- Is this object null?
             .jobRole(role)         // <-- Is this object null?
             .organization(org)     // <-- Is this object null?
             .user(user)
             .kycDocumentUrl(kycUrl)
             .status("PENDING")
             .build();

     // --- CRITICAL DEBUGGING ---
     logger.info("Service: PREPARING TO SAVE EMPLOYEE ENTITY. Details:");
     logger.info("--> Department Object: {}", (department != null ? "PRESENT with ID " + department.getDeptId() : "!!! NULL !!!"));
     logger.info("--> JobRole Object: {}", (role != null ? "PRESENT with ID " + role.getJobRoleId() : "!!! NULL !!!"));
     logger.info("--> Organization Object: {}", (org != null ? "PRESENT with ID " + org.getOrgId() : "!!! NULL !!!"));
     logger.info("--> User Object: {}", (user != null ? "PRESENT with ID " + user.getUserId() : "!!! NULL !!!"));
     logger.info("--> KYC URL: {}", kycUrl);

     try {
         employeeRepository.save(employee);
         logger.info("✅✅✅ SUCCESS: Employee entity appears to be saved with ID: {}", employee.getEmpId());
     } catch (Exception e) {
         logger.error("❌❌❌ CRITICAL FAILURE: Exception thrown during employeeRepository.save() call.", e);
         // Re-throw the exception so the transaction rolls back and the frontend gets an error
         throw new RuntimeException("Failed to save employee entity. Check logs for details.", e);
     }

        // Send Email Notification (optional but good)
        String subject = "Welcome to " + org.getOrgname() + "!";
        String message = "Dear " + name + ",\n\n" +
                "An employee account has been created for you. Your registration is now pending bank approval.\n\n" +
                "Your login credentials will be:\n" +
                "Email: " + email + "\n" +
                "Password: " + password + "\n\n" +
                "You will be notified once your account is active.\n\n" +
                "Regards,\n" +
                org.getOrgname() + " HR Team";
        emailService.sendSimpleEmail(email, subject, message);
        logger.info("Service: Welcome email sent to {}", email);

        return employeeMapper.toEmployeeResponse(employee);
    }

    @Override
    public List<EmployeeResponse> getEmployeesByOrg(Long orgId) {
        List<Employee> employees = employeeRepository.findByOrganizationOrgId(orgId);
        List<EmployeeResponse> responses = new ArrayList<>();
        for (Employee emp : employees) {
            responses.add(employeeMapper.toEmployeeResponse(emp));
        }
        return responses;
    }
    
 
    @Override
    @Transactional
    public void deleteEmployee(Long empId, Organization org) {
        logger.info("Service: Attempting to delete employee with ID: {} for Org ID: {}", empId, org.getOrgId());

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found."));

      
        if (!employee.getOrganization().getOrgId().equals(org.getOrgId())) {
            throw new SecurityException("You are not authorized to delete this employee.");
        }
        
        User user = employee.getUser();
        if(employee.getUser()!=null) {
        
        userRepository.delete(user);
        }
       
        
        logger.info("Deleting child records for Employee ID: {}", empId);
        
       
        List<PaymentRecord> paymentRecords = paymentRecordRepository.findByEmployee_EmpId(empId);
        if (!paymentRecords.isEmpty()) {
            paymentRecordRepository.deleteAllInBatch(paymentRecords); // More efficient
            logger.info("Deleted {} payment record(s).", paymentRecords.size());
        }

        
      List<SalarySlip> salarySlips = salarySlipRepository.findByEmployee_EmpId(empId);
      if (!salarySlips.isEmpty()) {
           salarySlipRepository.deleteAllInBatch(salarySlips);
          logger.info("Deleted {} salary slip(s).", salarySlips.size());
      }
        
     
        List<SalarySlipGrievance> grievances = grievanceRepository.findByEmployee_EmpId(empId);
        if (!grievances.isEmpty()) {
            grievanceRepository.deleteAllInBatch(grievances);
            logger.info("Deleted {} grievance(s).", grievances.size());
        }
        
        // Delete Work Records
        // Assuming you have a MonthlyWorkRecordRepository with a findByEmployee_EmpId method
        // List<MonthlyWorkRecord> workRecords = workRecordRepository.findByEmployee_EmpId(empId);
        // if (!workRecords.isEmpty()) {
        //     workRecordRepository.deleteAllInBatch(workRecords);
        //     logger.info("Deleted {} work record(s).", workRecords.size());
        // }

        // --- END FIX ---
        
        // Now, with all child dependencies removed, we can safely delete the employee.
        // The @OneToOne cascade on the 'user' field will still work to delete the user.
        employeeRepository.delete(employee);
        logger.info("Deleted employee record and associated user for ID: {}", empId);
    }
    
    @Override
    @Transactional
    public List<BulkEmployeeResponse> bulkUpload(MultipartFile csvFile, MultipartFile zipFile, Organization org) {
        List<BulkEmployeeResponse> responses = new ArrayList<>();
        Map<String, byte[]> kycDocs = new HashMap<>();

        // 1. Unzip all KYC documents from the ZIP file into memory
        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                if (!zipEntry.isDirectory()) {
                    kycDocs.put(zipEntry.getName(), zis.readAllBytes());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to process ZIP file: " + e.getMessage());
        } catch (java.io.IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

        // 2. Process the CSV file line by line
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(csvFile.getInputStream()))) {
            String line;
            reader.readLine(); // Skip header row

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                // Assuming CSV format: name,email,password,deptName,roleName,kycDocName
                if (data.length < 6) continue;

                String name = data[0].trim();
                String email = data[1].trim();
                String password = data[2].trim();
                String deptName = data[3].trim();
                String roleName = data[4].trim();
                String kycDocName = data[5].trim();

                try {
                    // 3. Validations for each row
                    if (userRepository.existsByEmail(email)) {
                        responses.add(new BulkEmployeeResponse(null, name, "SKIPPED", "Email already exists"));
                        continue;
                    }

                    byte[] kycFileBytes = kycDocs.get(kycDocName);
                    if (kycFileBytes == null) {
                        responses.add(new BulkEmployeeResponse(null, name, "FAILED", "KYC document not found in ZIP"));
                        continue;
                    }

                    Department department = departmentRepository.findByNameAndOrganizationOrgId(deptName, org.getOrgId())
                        .orElseThrow(() -> new ResourceNotFound("Department not found: " + deptName));
                    
                    JobRole jobRole = jobRoleRepository.findByRoleNameAndDepartmentDeptId(roleName, department.getDeptId())
                        .orElseThrow(() -> new ResourceNotFound("JobRole not found: " + roleName));

                    // 4. Upload KYC and create entities (similar to single employee creation)
                    String kycUrl = cloudinaryService.uploadFile(kycFileBytes, kycDocName, "employee_kyc_docs");

                    Role empRole = roleRepository.findByRoleName("EMPLOYEE").orElseThrow(() -> new ResourceNotFound("Role EMPLOYEE not found"));
                    
                    User user = User.builder()
                            .email(email)
                            .password(passwordEncoder.encode(password))
                            .roles(Collections.singleton(empRole))
                            .status("PENDING")
                            .build();

                    Employee employee = Employee.builder()
                            .name(name)
                            .department(department)
                            .jobRole(jobRole)
                            .organization(org)
                            .kycDocumentUrl(kycUrl)
                            .status("PENDING")
                            .build();
                    
                    user.setEmployee(employee);
                    employee.setUser(user);

                    Employee savedEmployee = employeeRepository.save(employee);
                    
                    responses.add(new BulkEmployeeResponse(savedEmployee.getEmpId(), name, "CREATED", null));

                } catch (Exception e) {
                    responses.add(new BulkEmployeeResponse(null, name, "FAILED", e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read CSV file: " + e.getMessage());
        } catch (java.io.IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

        return responses;
    }

	
}
