package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.PaymentRequestVendorDto;
import com.aurionpro.test.dto.PaymentResponseVendorDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.repository.VendorRepository;
import com.aurionpro.test.service.EmailService;
import com.aurionpro.test.service.PaymentRequestVendorService;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentRequestVendorController {

    private final PaymentRequestVendorService service;
    private final EmailService emailService;
    private final VendorRepository vendorRepository;
    private final UserRepository userRepo;
    private static final Logger logger = LoggerFactory.getLogger(PaymentRequestVendorController.class);
    @PreAuthorize("hasRole('VENDOR')")
    @PostMapping("/vendor/create") 
    public ResponseEntity<PaymentResponseVendorDto> createPaymentRequest(
            @RequestBody PaymentRequestVendorDto dto,
            Principal principal) {
       
        String vendorEmail = principal.getName();
        PaymentResponseVendorDto response = service.createPaymentRequest(dto, vendorEmail);
        return ResponseEntity.ok(response);
    }
//
//    // Vendor views all requests
//    @PreAuthorize("hasRole('VENDOR')")
//    @GetMapping("/vendor")
//    public ResponseEntity<List<PaymentResponseVendorDto>> getVendorPayments(Principal principal) {
//        return ResponseEntity.ok(service.getPaymentsForVendor(principal.getName() != null ? null : null)); // adapt to get vendorId
//    }
    @PreAuthorize("hasRole('VENDOR')")
    @GetMapping("/vendor") 
    public ResponseEntity<List<PaymentResponseVendorDto>> getVendorPayments(Principal principal) {
        String vendorEmail = principal.getName();
        logger.info("Fetching ALL payment requests for vendor with email: {}", vendorEmail);
        
       
        List<PaymentResponseVendorDto> response = service.getPaymentsForVendor(vendorEmail);
        
        logger.info("Found {} total payment request(s) for vendor {}", response.size(), vendorEmail);
        return ResponseEntity.ok(response);
    }
    
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/org")
    public ResponseEntity<List<PaymentResponseVendorDto>> getOrgPayments(Principal principal) {
        return ResponseEntity.ok(service.getPaymentsForOrganization(1L)); // adapt to orgId
    }

//    // Org pending requests
//    @PreAuthorize("hasRole('ORG_ADMIN')")
//    @GetMapping("/org/pending")
//    public ResponseEntity<List<PaymentResponseVendorDto>> getPendingOrgPayments(Principal principal) {
//        return ResponseEntity.ok(service.getPendingPaymentsForOrganization(1L));
//    }
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/org/pending")
    public ResponseEntity<List<PaymentResponseVendorDto>> getPendingOrgPayments(Principal principal) {
        
        String orgAdminEmail = principal.getName();

       
        User orgUser = userRepo.findByEmail(orgAdminEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization admin user not found."));

       
        Organization org = orgUser.getOrganization();
        if (org == null) {
            return ResponseEntity.status(403).body(Collections.emptyList());
        }

      
        List<PaymentResponseVendorDto> payments = service.getPendingPaymentsForOrganization(org.getOrgId());
        return ResponseEntity.ok(payments);
    }
   

        // -----------------------------
 // -----------------------------
 // ORG ADMIN APPROVES PAYMENT
 // -----------------------------
 @PreAuthorize("hasRole('ORG_ADMIN')")
 @PostMapping("/org/approve/{id}")
 public ResponseEntity<PaymentResponseVendorDto> approveOrg(@PathVariable Long id) {
     PaymentResponseVendorDto response = service.approvePaymentOrg(id);

     try {
         Vendor vendor = vendorRepository.findById(response.getVendorId())
                 .orElseThrow(() -> new RuntimeException("Vendor not found"));

         if (vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty()) {
             String subject = "Payment Approved by Organization";
             String body = "Dear " + vendor.getVendorName() + ",\n\n" +
                           "Your payment request (ID: " + response.getPaymentId() + ") has been approved by your organization.\n" +
                           "Amount: ₹" + response.getAmount() + "\n" +
                           "Status: " + response.getStatuss() + "\n\n" +
                           "The request will now be sent to the bank for further approval.\n\n" +
                           "Best Regards,\nOrganization Finance Team";

             emailService.sendSimpleEmail(vendor.getVendorEmail(), subject, body);
         }

     } catch (Exception e) {
         System.err.println("Failed to send Org Approval email: " + e.getMessage());
     }

     return ResponseEntity.ok(response);
 }

 // -----------------------------
 // ORG ADMIN REJECTS PAYMENT
 // -----------------------------
 @PreAuthorize("hasRole('ORG_ADMIN')")
 @PostMapping("/org/reject/{id}")
 public ResponseEntity<PaymentResponseVendorDto> rejectOrg(@PathVariable Long id,
                                                           @RequestParam String reason) {
     PaymentResponseVendorDto response = service.rejectPaymentOrg(id, reason);

     try {
         Vendor vendor = vendorRepository.findById(response.getVendorId())
                 .orElseThrow(() -> new RuntimeException("Vendor not found"));

         if (vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty()) {
             String subject = "Payment Request Rejected by Organization";
             String body = "Dear " + vendor.getVendorName() + ",\n\n" +
                           "Your payment request (ID: " + response.getPaymentId() + ") has been rejected by your organization.\n" +
                           "Amount: ₹" + response.getAmount() + "\n" +
                           "Status: " + response.getStatuss() + "\n" +
                           "Reason: " + reason + "\n\n" +
                           "For more details, please contact your organization representative.\n\n" +
                           "Best Regards,\nOrganization Finance Team";

             emailService.sendSimpleEmail(vendor.getVendorEmail(), subject, body);
         }

     } catch (Exception e) {
         System.err.println("Failed to send Org Rejection email: " + e.getMessage());
     }

     return ResponseEntity.ok(response);
 }

 // -----------------------------
 // BANK ADMIN APPROVES PAYMENT
 // -----------------------------
 @PreAuthorize("hasRole('BANK_ADMIN')")
 @PostMapping("/bank/approve/{id}")
 public ResponseEntity<PaymentResponseVendorDto> approveBank(@PathVariable Long id) {
     PaymentResponseVendorDto response = service.approvePaymentBank(id);

     try {
         Vendor vendor = vendorRepository.findById(response.getVendorId())
                 .orElseThrow(() -> new RuntimeException("Vendor not found"));

         if (vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty()) {
             String subject = "Payment Approved by Bank";
             String body = "Dear " + vendor.getVendorName() + ",\n\n" +
                           "Your payment request (ID: " + response.getPaymentId() + ") has been approved by the bank.\n" +
                           "Amount: ₹" + response.getAmount() + "\n" +
                           "Status: " + response.getStatuss() + "\n\n" +
                           "The payment has been processed successfully and will be credited soon.\n\n" +
                           "Best Regards,\nBank Finance Department";

             emailService.sendSimpleEmail(vendor.getVendorEmail(), subject, body);
         }

     } catch (Exception e) {
         System.err.println("Failed to send Bank Approval email: " + e.getMessage());
     }

     return ResponseEntity.ok(response);
 }

 // -----------------------------
 // BANK ADMIN REJECTS PAYMENT
 // -----------------------------
 @PreAuthorize("hasRole('BANK_ADMIN')")
 @PostMapping("/bank/reject/{id}")
 public ResponseEntity<PaymentResponseVendorDto> rejectBank(@PathVariable Long id,
                                                            @RequestParam String reason) {
     PaymentResponseVendorDto response = service.rejectPaymentBank(id, reason);

     try {
         Vendor vendor = vendorRepository.findById(response.getVendorId())
                 .orElseThrow(() -> new RuntimeException("Vendor not found"));

         if (vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty()) {
             String subject = "Payment Rejected by Bank";
             String body = "Dear " + vendor.getVendorName() + ",\n\n" +
                           "Your payment request (ID: " + response.getPaymentId() + ") has been rejected by the bank.\n" +
                           "Amount: ₹" + response.getAmount() + "\n" +
                           "Status: " + response.getStatuss() + "\n" +
                           "Reason: " + reason + "\n\n" +
                           "For more details, please contact your bank representative.\n\n" +
                           "Best Regards,\nBank Finance Department";

             emailService.sendSimpleEmail(vendor.getVendorEmail(), subject, body);
         }

     } catch (Exception e) {
         System.err.println("Failed to send Bank Rejection email: " + e.getMessage());
     }

     return ResponseEntity.ok(response);
 }

 @PreAuthorize("hasRole('BANK_ADMIN')") 
 @GetMapping("/bank/pending") 
 public ResponseEntity<List<PaymentResponseVendorDto>> getPendingBankPayments() {
	 return ResponseEntity.ok(service.getPendingPaymentsForBank()); }
    }






  
