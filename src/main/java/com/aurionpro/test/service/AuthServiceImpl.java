package com.aurionpro.test.service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.LoginRequest;
import com.aurionpro.test.dto.LoginResponse;
import com.aurionpro.test.dto.RegisterOrganizationRequest;
import com.aurionpro.test.dto.RegisterOrganizationResponse;
import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.Role;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.UserMapper;
import com.aurionpro.test.repository.ClientRepository;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.RoleRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.repository.VendorRepository;
import com.aurionpro.test.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final EmailService emailService;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final VendorRepository vendorRepository;

    // ORG_ADMIN registration
    @Override
    public RegisterOrganizationResponse registerOrganization(RegisterOrganizationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Role orgRole = roleRepository.findByRoleName("ORG_ADMIN")
                .orElseThrow(() -> new ResourceNotFound("Role not found"));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Collections.singleton(orgRole))
                .status("PENDING")
                .build();
        userRepository.save(user);

        Organization org = Organization.builder()
                .orgname(request.getOrgname())
                .user(user)
                .orgemail(request.getEmail())
                .status("PENDING")
                .kycToken(UUID.randomUUID().toString())
                .build();
        organizationRepository.save(org);

        String subject = "Complete Your Organization Registration";
        String body = "Hello " + request.getOrgname() + ",\n\n" +
                      "Your KYC token is: " + org.getKycToken() + "\n\n" +
                      "Please use this token to complete your registration.";
        emailService.sendSimpleEmail(user.getEmail(), subject, body);

        return userMapper.toRegisterOrgResponse(org);
    }

    // ORG_ADMIN login
    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = jwtTokenProvider.generateToken(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        Long orgId = null;

        if (user.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ORG_ADMIN"))) {
            List<Organization> orgs = organizationRepository.findByUser(user);
            if (orgs.isEmpty()) throw new ResourceNotFound("Organization not found for user: " + user.getEmail());

            Organization org = orgs.get(0);
            if (!"ACTIVE".equals(org.getStatus())) {
                throw new RuntimeException("Organization is not approved. Current status: " + org.getStatus());
            }
            orgId = org.getOrgId();
        }

        return userMapper.toLoginResponse(user, token, orgId);
    }
//
//    @Override
//    public LoginResponse loginEmployee(LoginRequest request) {
//        // Authenticate first
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//        );
//
//        // Load user
//        User user = userRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        // Ensure EMPLOYEE role
//        if (user.getRoles().stream().noneMatch(r -> r.getRoleName().equals("EMPLOYEE"))) {
//            throw new RuntimeException("User is not an employee");
//        }
//
//        Employee employee = employeeRepository.findByUser(user)
//                .orElseThrow(() -> new ResourceNotFound("Employee not found"));
//
//        // Block login if employee is not approved yet
//        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
//            throw new RuntimeException(
//                "Employee cannot login until bank approves. Current status: " + employee.getStatus()
//            );
//        }
//
//        // Generate token only if status is ACTIVE
//        String token = jwtTokenProvider.generateToken(authentication);
//
//        return userMapper.toLoginResponse(user, token, employee.getOrganization().getOrgId());
//    }


    @Override
    public LoginResponse loginEmployee(LoginRequest request) {
        // Step 1: Authenticate username and password.
        // If credentials are bad, this will throw a BadCredentialsException.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Step 2: Get the User entity from the database.
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFound("User not found after successful authentication. This should not happen."));

        // Step 3: Find the associated Employee record.
        Employee employee = employeeRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFound("No employee record is associated with this user account."));

        // --- THE CRITICAL SECURITY FIX IS HERE ---
        // Step 4: Check the employee's status.
        // We must check for "ACTIVE". Any other status (PENDING, REJECTED, etc.) is forbidden.
        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            // If the status is not ACTIVE, throw an exception to stop the login process.
            // This prevents a token from ever being generated.
            throw new DisabledException("Employee account is not active. Please wait for bank admin approval. Current status: " + employee.getStatus());
        }
        // --- END OF FIX ---

        // Step 5: Only if the status is ACTIVE, generate and return the token.
        String token = jwtTokenProvider.generateToken(authentication);

        return userMapper.toLoginResponse(user, token, employee.getOrganization().getOrgId());
    }

    
//    @Override
//    public LoginResponse loginclient(LoginRequest request) {
//        // Authenticate first
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//        );
//
//        // Load user
//        User user = userRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        // Ensure EMPLOYEE role
//        if (user.getRoles().stream().noneMatch(r -> r.getRoleName().equals("CLIENT"))) {
//            throw new RuntimeException("User is not an client");
//        }
//
//        Client client = clientRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new ResourceNotFound("client not found"));
//
////        // Block login if employee is not approved yet
////        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
////            throw new RuntimeException(
////                "Employee cannot login until bank approves. Current status: " + employee.getStatus()
////            );
////        }
//
//        // Generate token only if status is ACTIVE
//        String token = jwtTokenProvider.generateToken(authentication);
//
//        return userMapper.toLoginResponse(user, token, client.getOrganization().getOrgId());
//    }
//    
//    @Override
//    public LoginResponse loginvendor(LoginRequest request) {
//        // Authenticate first
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//        );
//
//        // Load user
//        User user = userRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        // Ensure EMPLOYEE role
//        if (user.getRoles().stream().noneMatch(r -> r.getRoleName().equals("VENDOR"))) {
//            throw new RuntimeException("User is not an vendor");
//        }
//
//        Vendor vendor = vendorRepository.findByVendorEmail(request.getEmail())
//                .orElseThrow(() -> new ResourceNotFound("vendor not found"));
//
////        // Block login if employee is not approved yet
////        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
////            throw new RuntimeException(
////                "Employee cannot login until bank approves. Current status: " + employee.getStatus()
////            );
////        }
//
//        // Generate token only if status is ACTIVE
//        String token = jwtTokenProvider.generateToken(authentication);
//
//        return userMapper.toLoginResponse(user, token, vendor.getOrganization().getOrgId());
//    }


//    @Override
//    public EmployeeResponse createEmployee(CreateEmployeeRequest request, Long orgId) {
//        if (userRepository.existsByEmail(request.getEmail())) {
//            throw new RuntimeException("Email already exists");
//        }
//
//        Role empRole = roleRepository.findByRoleName("EMPLOYEE")
//                .orElseThrow(() -> new ResourceNotFound("Role not found: EMPLOYEE"));
//
//        User user = User.builder()
//                .email(request.getEmail())
//                .password(passwordEncoder.encode(request.getPassword()))
//                .roles(Collections.singleton(empRole))
//                .status("PENDING") // user account status
//                .build();
//        userRepository.save(user);
//
//        Organization org = organizationRepository.findById(orgId)
//                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
//
//        Employee employee = Employee.builder()
//                .name(request.getName())
//                .organization(org)
//                .user(user)
//                .status("UNDER_PROCESS") // Employee cannot login yet
//                .build();
//        employeeRepository.save(employee);
//
//        return EmployeeResponse.builder()
//                .empId(employee.getEmpId())
//                .name(employee.getName())
//                .email(user.getEmail())
//                .status(employee.getStatus())
//                .kycDocumentUrl(employee.getKycDocumentUrl())
//                .build();
//    }
    
    @Override
    public LoginResponse loginClient(LoginRequest request) {
        // 1. Authenticate username and password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. Find the User record
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFound("User not found after successful authentication."));

        // 3. Find the associated Client record to get the orgId
        Client client = clientRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFound("No client record is associated with this user account."));

        // 4. Check if the Client's role is correct (optional but good practice)
        if (user.getRoles().stream().noneMatch(r -> r.getRoleName().equals("CLIENT"))) {
            throw new SecurityException("User does not have CLIENT role.");
        }

        // 5. Generate and return the token
        String token = jwtTokenProvider.generateToken(authentication);
        return userMapper.toLoginResponse(user, token, client.getOrganization().getOrgId());
    }

    @Override
    public LoginResponse loginVendor(LoginRequest request) {
        // 1. Authenticate username and password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. Find the User record
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFound("User not found after successful authentication."));

        // 3. Find the associated Vendor record to get the orgId
        Vendor vendor = vendorRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFound("No vendor record is associated with this user account."));
        
        // 4. Check if the Vendor's role is correct
        if (user.getRoles().stream().noneMatch(r -> r.getRoleName().equals("VENDOR"))) {
            throw new SecurityException("User does not have VENDOR role.");
        }

        // 5. Generate and return the token
        String token = jwtTokenProvider.generateToken(authentication);
        return userMapper.toLoginResponse(user, token, vendor.getOrganization().getOrgId());
    }

}
