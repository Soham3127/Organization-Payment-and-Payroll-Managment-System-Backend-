package com.aurionpro.test.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.test.dto.OrganizationResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.service.OrganizationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;
   // private final OrganizationRepository organizationRepository;

    @PostMapping("/kyc")
    public ResponseEntity<?> uploadKyc(@RequestParam("token") String token,
                                       @RequestParam("email") String email,
                                       @RequestParam("password") String password,
                                       @RequestParam("kycDoc") MultipartFile kycDoc) {
    
        OrganizationResponse response = organizationService.uploadKyc(token, email, password, kycDoc);
        return ResponseEntity.ok(response);
    }
}
