package com.aurionpro.test.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.LoginRequest;
import com.aurionpro.test.dto.LoginResponse;
import com.aurionpro.test.dto.RegisterOrganizationRequest;
import com.aurionpro.test.dto.RegisterOrganizationResponse;
import com.aurionpro.test.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ORG_ADMIN registration
    @PostMapping("/register")
    public ResponseEntity<RegisterOrganizationResponse> registerOrganization(
            @RequestBody RegisterOrganizationRequest request) {
        return ResponseEntity.ok(authService.registerOrganization(request));
    }

    // ORG_ADMIN login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // EMPLOYEE login
    @PostMapping("/login-employee")
    public ResponseEntity<LoginResponse> loginEmployee(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.loginEmployee(request));
    }
    
    //CLIENT login
    
    @PostMapping("/login-client")
    public ResponseEntity<LoginResponse> loginClient(@RequestBody LoginRequest request) {
       
        return ResponseEntity.ok(authService.loginClient(request));
    }

   //VENDOR login
    @PostMapping("/login-vendor")
    public ResponseEntity<LoginResponse> loginVendor(@RequestBody LoginRequest request) {
     
        return ResponseEntity.ok(authService.loginVendor(request));
    }
}
