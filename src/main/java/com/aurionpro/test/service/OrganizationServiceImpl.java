package com.aurionpro.test.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.test.dto.OrganizationResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.OrganizationMapper;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final OrganizationMapper organizationMapper;

    @Override
    public OrganizationResponse uploadKyc(String token, String email, String password, MultipartFile kycDoc) {

        // 1️⃣ Fetch user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found with email: " + email));

        // 2️⃣ Fetch organization linked to user (safe handling for multiple orgs)
        List<Organization> orgs = organizationRepository.findByUser(user);
        if (orgs.isEmpty()) {
            throw new ResourceNotFound("Organization not found for user: " + email);
        }
        Organization org = orgs.get(0); // pick the first organization

        // 3️⃣ Upload KYC document to Cloudinary
        String kycUrl = cloudinaryService.uploadFile(kycDoc, "org_kyc_docs");

        // 4️⃣ Update organization fields
        org.setKycDocumentUrl(kycUrl);
        org.setStatus("UNDER_PROCESS");
        organizationRepository.save(org);

        // 5️⃣ Return clean response
        return OrganizationResponse.builder()
                .orgId(org.getOrgId())
                .name(org.getOrgname())
                .email(user.getEmail())
                .status(org.getStatus())
                .kycUrl(kycUrl)
                .build();
    }

    @Override
    public OrganizationResponse getMyOrganization() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        // Fetch user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        // Fetch organization safely
        List<Organization> orgs = organizationRepository.findByUser(user);
        if (orgs.isEmpty()) {
            throw new ResourceNotFound("Organization not found for user: " + email);
        }
        Organization org = orgs.get(0); // pick the first organization

        return organizationMapper.toOrganizationResponse(org);
    }
}
