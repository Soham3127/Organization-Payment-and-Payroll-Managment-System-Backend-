package com.aurionpro.test.service;

import com.aurionpro.test.dto.CreateEmployeeRequest;
import com.aurionpro.test.dto.EmployeeResponse;
import com.aurionpro.test.dto.LoginRequest;
import com.aurionpro.test.dto.LoginResponse;
import com.aurionpro.test.dto.RegisterOrganizationRequest;
import com.aurionpro.test.dto.RegisterOrganizationResponse;

public interface AuthService {

    RegisterOrganizationResponse registerOrganization(RegisterOrganizationRequest request);

    LoginResponse login(LoginRequest request); // ORG_ADMIN login

    LoginResponse loginEmployee(LoginRequest request); // EMPLOYEE login
   // EmployeeResponse createEmployee(CreateEmployeeRequest request, Long orgId);
//    LoginResponse loginclient(LoginRequest request);
//    LoginResponse loginvendor(LoginRequest request) ;
    
    LoginResponse loginClient(LoginRequest request); // NEW
    LoginResponse loginVendor(LoginRequest request);
}
