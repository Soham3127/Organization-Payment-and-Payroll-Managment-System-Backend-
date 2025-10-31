package com.aurionpro.test.controller;

import com.aurionpro.test.dto.VendorRequestDto;
import com.aurionpro.test.dto.VendorResponseDto;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.service.EmailService;
import com.aurionpro.test.service.VendorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @PreAuthorize("hasRole('ORG_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<?> registerVendor(Principal principal,
                                            @RequestBody VendorRequestDto request) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (loggedInUser.getOrganization() == null) {
            return ResponseEntity.status(403).body("You are not associated with any organization");
        }

        request.setOrganizationId(loggedInUser.getOrganization().getOrgId());

        try {
            VendorResponseDto response = vendorService.registerVendor(request);

            // Send email to vendor
            String vendorEmail = response.getVendorEmail();  // assuming DTO contains email
            String vendorPassword = response.getPassword();  // assuming DTO returns generated password
            String subject = "Welcome! Your Vendor Account is Created";
            String body = String.format(
                    "Hello %s,\n\nYour vendor account has been created.\nEmail: %s\nPassword: %s\n\nPlease login and change your password.",
                    response.getVendorName(), vendorEmail, vendorPassword
            );

            emailService.sendSimpleEmail(vendorEmail, subject, body);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/organization")
    public ResponseEntity<?> getVendorsByOrganization(Principal principal) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (loggedInUser.getOrganization() == null) {
            return ResponseEntity.status(403).body("You are not associated with any organization");
        }

        Long orgId = loggedInUser.getOrganization().getOrgId();
        List<VendorResponseDto> vendors = vendorService.getAllVendorsByOrganization(orgId);

        if (vendors.isEmpty()) {
            return ResponseEntity.status(404).body("No vendors found for your organization");
        }

        return ResponseEntity.ok(vendors);
    }

    @PreAuthorize("hasAnyRole('ORG_ADMIN', 'VENDOR')")
    @GetMapping("/{vendorId}")
    public ResponseEntity<?> getVendorById(Principal principal,
                                           @PathVariable Long vendorId) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            VendorResponseDto vendor = vendorService.getVendorById(vendorId);

            boolean isVendor = loggedInUser.getRoles()
                    .stream()
                    .anyMatch(role -> role.getRoleName().equalsIgnoreCase("ROLE_VENDOR"));

            boolean isOrgAdmin = loggedInUser.getRoles()
                    .stream()
                    .anyMatch(role -> role.getRoleName().equalsIgnoreCase("ROLE_ORG_ADMIN"));

            if (isVendor && !vendor.getVendorEmail().equalsIgnoreCase(loggedInUser.getEmail())) {
                return ResponseEntity.status(403)
                        .body("Unauthorized: You can only access your own vendor details");
            }

            if (isOrgAdmin && !vendor.getOrganizationId().equals(loggedInUser.getOrganization().getOrgId())) {
                return ResponseEntity.status(403)
                        .body("Unauthorized: This vendor does not belong to your organization");
            }

            return ResponseEntity.ok(vendor);

        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body("Vendor not found");
        }
    }
}
