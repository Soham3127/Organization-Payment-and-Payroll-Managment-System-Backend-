package com.aurionpro.test.service;

import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.test.dto.OrganizationResponse;

public interface OrganizationService {

OrganizationResponse getMyOrganization();
OrganizationResponse uploadKyc(String token, String email, String password, MultipartFile kycDoc);

}


