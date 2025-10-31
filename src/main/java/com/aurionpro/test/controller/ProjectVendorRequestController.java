package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;

import org.slf4j.Logger; // Add this import
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.ProjectVendorRequestDto;
import com.aurionpro.test.dto.ProjectVendorResponseDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.repository.VendorRepository;
import com.aurionpro.test.service.EmailService;
import com.aurionpro.test.service.ProjectVendorRequestService;

import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/projects/vendor")
@RequiredArgsConstructor
public class ProjectVendorRequestController {

    private final ProjectVendorRequestService projectService;
    private final UserRepository userRepo;
    private final VendorRepository vendorRepository;
    private final OrganizationRepository organizationRepository;
    
    private final EmailService emailService;
//    @PreAuthorize("hasRole('ORG_ADMIN')")
//    @PostMapping("/create")
//    public ResponseEntity<ProjectVendorResponseDto> createProjectRequest(@RequestBody ProjectVendorRequestDto dto,
//                                                                         Principal principal) {
//     
//        String email = principal.getName();
//
//        User orgUser = userRepo.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        Organization org = orgUser.getOrganization();
//        if (org == null)
//            throw new ResourceNotFound("Organization not found for this user");
//
//       
//        Vendor vendor = vendorRepository.findById(dto.getVendorId())
//                .orElseThrow(() -> new ResourceNotFound("Vendor not found"));
//
//        // 3️⃣ Verify vendor belongs to same organization
//        if (!vendor.getOrganization().getOrgId().equals(org.getOrgId())) {
//            throw new RuntimeException("Vendor does not belong to your organization");
//        }
//
//        // 4️⃣ Create project request
//        ProjectVendorResponseDto response = projectService.createProjectRequest(dto, vendor, org);
//
//        // 5️⃣ Send email to vendor
//        try {
//            String subject = "New Project Request from " + org.getOrgname();
//
//            String body = """
//                    <html>
//                        <body>
//                            <h2 style="color:#2e86de;">New Project Request</h2>
//                            <p>Dear <strong>%s</strong>,</p>
//                            <p>The organization <strong>%s</strong> has created a new project request for you.</p>
//                            <p><strong>Project Title:</strong> %s</p>
//                            <p><strong>Description:</strong> %s</p>
//                            <p><strong>Requested Amount:</strong> ₹%.2f</p>
//                            <br>
//                            <p>Please log in to your vendor portal to review the details and take necessary actions.</p>
//                            <br>
//                            <p>Best Regards,</p>
//                            <p><strong>%s Team</strong></p>
//                        </body>
//                    </html>
//                    """.formatted(
//                            vendor.getVendorName(),
//                            org.getOrgname(),
//                            response.getProjectName() != null ? response.getProjectName() : "N/A",
//                            response.getDescription() != null ? response.getDescription() : "No description provided",
//                          //  response.getAmount() != null ? response.getAmount() : 0.0,
//                            org.getOrgname()
//                    );
//
//            if (vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty()) {
//                emailService.sendEmailWithAttachment(vendor.getVendorEmail(), subject, body, null);
//            } else {
//                System.err.println("Vendor email not available — skipping notification.");
//            }
//
//        } catch (Exception e) {
//            System.err.println("Failed to send vendor notification email: " + e.getMessage());
//        }
//
//        // 6️⃣ Return response
//        return ResponseEntity.ok(response);
//    }
    
       @PreAuthorize("hasRole('ORG_ADMIN')")
       @PostMapping("/create")
    public ResponseEntity<ProjectVendorResponseDto> createProjectRequest(
            @RequestBody ProjectVendorRequestDto dto,
            Principal principal) {

        String email = principal.getName();

        User orgUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found"));

       
        Organization org = orgUser.getOrganization();
        if (org == null)
            throw new ResourceNotFound("Organization not found for this user");

        
        Vendor vendor = vendorRepository.findById(dto.getVendorId())
                .orElseThrow(() -> new ResourceNotFound("Vendor not found"));

     
        if (!vendor.getOrganization().getOrgId().equals(org.getOrgId())) {
            throw new RuntimeException("Vendor does not belong to your organization");
        }

       
        ProjectVendorResponseDto response = projectService.createProjectRequest(dto, vendor, org);

       
        try {
            String subject = "New Project Request from " + org.getOrgname();

            String body = String.format(
                    "Dear %s,\n\n" +
                    "The organization %s has created a new project request for you.\n\n" +
                    "Project Title: %s\n" +
                    "Description: %s\n\n" +
                    "Please log in to your vendor portal to review the details and take necessary actions.\n\n" +
                    "Best Regards,\n" +
                    "%s Team",
                    vendor.getVendorName(),
                    org.getOrgname(),
                    response.getProjectName() != null ? response.getProjectName() : "N/A",
                    response.getDescription() != null ? response.getDescription() : "No description provided",
                    org.getOrgname()
            );

            if (vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty()) {
                emailService.sendSimpleEmail(vendor.getVendorEmail(), subject, body);
            } else {
                System.err.println("Vendor email not available — skipping notification.");
            }

        } catch (Exception e) {
            System.err.println("Failed to send vendor notification email: " + e.getMessage());
        }

      
        return ResponseEntity.ok(response);
    }

//    @PreAuthorize("hasRole('VENDOR')")
//    @GetMapping("/vendor")
//    public ResponseEntity<?> getRequestsForVendor(Principal principal) {
//        User vendorUser = userRepo.findByEmail(principal.getName())
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        if (vendorUser.getVendor() == null) {
//            return ResponseEntity.status(403).body("Unauthorized: Only vendors can view their project requests");
//        }
//
//        Long vendorId = vendorUser.getVendor().getVendorId();
//        List<ProjectVendorResponseDto> requests = projectService.getRequestsForVendor(vendorId);
//
//        return ResponseEntity.ok(requests);
//    }
    private static final Logger logger = LoggerFactory.getLogger(ProjectVendorRequestController.class);

    @PreAuthorize("hasRole('VENDOR')")
    @GetMapping("/vendor")
    public ResponseEntity<?> getRequestsForVendor(Principal principal) {
       
        String vendorEmail = principal.getName();
        logger.info("Attempting to fetch service requests for vendor with email: {}", vendorEmail);

      
        User vendorUser = userRepo.findByEmail(vendorEmail)
                .orElseThrow(() -> {
                    logger.error("CRITICAL: User not found in database for email: {}", vendorEmail);
                    return new ResourceNotFound("User not found with email: " + vendorEmail);
                });

      
        Vendor vendor = vendorUser.getVendor();
        if (vendor == null) {
        
            logger.error("SECURITY ALERT: User '{}' with ROLE_VENDOR has no associated Vendor entity.", vendorEmail);
            return ResponseEntity.status(403).body("Unauthorized: The logged-in user is not properly configured as a vendor.");
        }

       
        Long vendorId = vendor.getVendorId();
        logger.info("Found vendor entity with ID: {}. Querying for their service requests.", vendorId);
        
        List<ProjectVendorResponseDto> requests = projectService.getRequestsForVendor(vendorId);
        logger.info("Found {} service request(s) for vendor ID: {}", requests.size(), vendorId);

      
        return ResponseEntity.ok(requests);
    }
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/organization")
    public ResponseEntity<?> getRequestsForOrganization(Principal principal) {
        User orgUser = userRepo.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        Organization org = orgUser.getOrganization();
        if (org == null) return ResponseEntity.status(403).body("User not associated with any organization");

        List<ProjectVendorResponseDto> requests = projectService.getRequestsForOrganization(org.getOrgId());

        return ResponseEntity.ok(requests);
    }
    
    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<ProjectVendorResponseDto> approveServiceRequest(
            @PathVariable Long requestId, Principal principal) {
        
        // We pass the principal to the service to verify the vendor owns this request
        ProjectVendorResponseDto response = projectService.updateRequestStatus(requestId, PStatus.ACCEPTED, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<ProjectVendorResponseDto> rejectServiceRequest(
            @PathVariable Long requestId, Principal principal) {

        ProjectVendorResponseDto response = projectService.updateRequestStatus(requestId, PStatus.REJECTED, principal.getName());
        return ResponseEntity.ok(response);
    }
}
