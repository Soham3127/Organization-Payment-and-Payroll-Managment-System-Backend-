package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.PaymentRequestClientDTO;
import com.aurionpro.test.dto.PaymentRequestClientResponse;
import com.aurionpro.test.entity.PaymentRequestClient;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.PaymentRequestClientMapper;
import com.aurionpro.test.repository.ClientRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PaymentRequestClientRepository;
import com.aurionpro.test.repository.ProjectRequestRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.service.EmailService;
import com.aurionpro.test.service.PaymentRequestClientService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentRequestClientController {

    private final PaymentRequestClientService paymentService;
    private final UserRepository userRepository;
    private final PaymentRequestClientMapper paymentMapper;
    private final PaymentRequestClientRepository paymentRepo;
    private final ClientRepository clientRepository;
    private final EmailService emailService;
    private final OrganizationRepository organizationRepository;
    private ProjectRequestRepository projectRequestRepository;
  
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<PaymentRequestClientResponse> createPaymentRequest(
            Principal principal, @RequestBody PaymentRequestClientDTO request) {

        String email = principal.getName();
    Long orgId = organizationRepository.findByOrgemail(email).orElseThrow(() -> new ResourceNotFound("Org not found")).getOrgId();

        PaymentRequestClientResponse response = paymentService.createPaymentRequest(request,orgId);
        return ResponseEntity.ok(response);
    }


   
    @PreAuthorize("hasRole('CLIENT')")
    @PutMapping("/approve/{paymentId}")
    public ResponseEntity<PaymentRequestClientResponse> approvePayment(
            Principal principal, @PathVariable Long paymentId) {
    	  PaymentRequestClientResponse response = paymentService.approvePayment(paymentId, principal);

//        String email = principal.getName();
//        User loggedInUser = userRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        if (loggedInUser.getClient() == null) {
//            return ResponseEntity.status(403).build();
//        }
//
//        PaymentRequestClient payment = paymentRepo.findById(paymentId)
//                .orElseThrow(() -> new ResourceNotFound("Payment request not found"));
//
//        // Check if this payment belongs to the logged-in client
//        if (!payment.getClient().getClientId().equals(loggedInUser.getClient().getClientId())) {
//            return ResponseEntity.status(403).build();
//        }
////
////        payment.setStatus(PStatus.APPROVED);
////        paymentRepo.save(payment);
//        payment.setStatus(PStatus.APPROVED);
//        paymentRepo.save(payment);
//
//        // 2. Get the associated project request
//        ProjectRequest project = payment.getProjectRequest();
//        if (project != null) {
//            // 3. Update the project's status to show it has been actioned
//            project.setStatus(PStatus.COMPLETED); // Or IN_PROGRESS, whichever makes more sense
//            projectRequestRepository.save(project); // You need to inject ProjectRequestRepository
//        }

        // Send email
//        String toEmail = payment.getClient().getEmail();
//        String subject = "Payment Request Approved";
//        String body = "Your payment request for project '" 
//                + payment.getProjectRequest().getProjectTitle() 
//                + "' has been APPROVED. Amount: " + payment.getAmount();
//        emailService.sendSimpleEmail(toEmail, subject, body);
//
//        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    	  try {
    	        // Fetch full details for email
    	        String email = principal.getName();
    	        PaymentRequestClient payment = paymentRepo.findById(paymentId)
    	                .orElseThrow(() -> new ResourceNotFound("Payment request not found"));

    	        if (payment.getClient() != null && payment.getClient().getEmail() != null) {
    	            String toEmail = payment.getOrganization().getOrgemail();
    	            String subject = "Payment Request Approved";
    	            String body = "Dear " + payment.getClient().getClientName() + ",\n\n" +
    	                    "Your payment request for project '" +
    	                    payment.getProjectRequest().getProjectTitle() +
    	                    "' has been APPROVED.\n\n" +
    	                    "Amount: ₹" + payment.getAmount() + "\n\n" +
    	                    "Thank you,\nClient Portal Team";

    	            emailService.sendSimpleEmail(toEmail, subject, body);
    	        }
    	    } catch (Exception e) {
    	        System.err.println("⚠️ Email sending failed: " + e.getMessage());
    	    }
    	  return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PutMapping("/reject/{paymentId}")
    public ResponseEntity<PaymentRequestClientResponse> rejectPayment(
            Principal principal, @RequestParam String reason,@PathVariable Long paymentId) {

//        String email = principal.getName();
//        User loggedInUser = userRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFound("User not found"));
//
//        if (loggedInUser.getClient() == null) {
//            return ResponseEntity.status(403).build();
//        }
//
//        PaymentRequestClient payment = paymentRepo.findById(paymentId)
//                .orElseThrow(() -> new ResourceNotFound("Payment request not found"));
//
//        // Check if this payment belongs to the logged-in client
//        if (!payment.getClient().getClientId().equals(loggedInUser.getClient().getClientId())) {
//            return ResponseEntity.status(403).build();
//        }
//
////        payment.setStatus(PStatus.REJECTED);
////        paymentRepo.save(payment);
//        payment.setStatus(PStatus.REJECTED);
//        paymentRepo.save(payment);
//
//        // 2. Get the associated project request
//        ProjectRequest project = payment.getProjectRequest();
//        if (project != null) {
//            // 3. Update the project's status. It's now also "completed" from the org's perspective.
//            project.setStatus(PStatus.COMPLETED); // Or you could use a REJECTED status here too
//            projectRequestRepository.save(project);
//        }
//
//        // Send email
//        String toEmail = payment.getClient().getEmail();
//        String subject = "Payment Request Rejected";
//        String body = "Your payment request for project '" 
//                + payment.getProjectRequest().getProjectTitle() 
//                + "' has been REJECTED. Amount: " + payment.getAmount();
//        emailService.sendSimpleEmail(toEmail, subject, body);
//    
//        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    	 PaymentRequestClientResponse response = paymentService.rejectPayment(paymentId, reason,principal);
    	    
    	 try {
    	        // Fetch full details for email
    	        String email = principal.getName();
    	        PaymentRequestClient payment = paymentRepo.findById(paymentId)
    	                .orElseThrow(() -> new ResourceNotFound("Payment request not found"));

    	        if (payment.getClient() != null && payment.getClient().getEmail() != null) {
    	            String toEmail = payment.getOrganization().getOrgemail();
    	            String subject = "Payment Request Rejected";
    	            String body = "Dear " + payment.getClient().getClientName() + ",\n\n" +
    	                    "Your payment request for project '" +
    	                    payment.getProjectRequest().getProjectTitle() +
    	                    "' has been REJECTED.\n\n" +
    	                    "Amount: ₹" + payment.getAmount() + "\n\n" +
    	                    "Thank you,\nClient Portal Team";

    	            emailService.sendSimpleEmail(toEmail, subject, body);
    	        }
    	    } catch (Exception e) {
    	        System.err.println("⚠️ Email sending failed: " + e.getMessage());
    	    }
    	    
    	    return ResponseEntity.ok(response);
    }
    
    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/my-payments")
    public ResponseEntity<List<PaymentRequestClientResponse>> getPaymentsByClient(Principal principal) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        if (loggedInUser.getClient() == null) {
            return ResponseEntity.status(403).build();
        }

        Long clientId = loggedInUser.getClient().getClientId();
        List<PaymentRequestClientResponse> payments = paymentService.getPaymentsByClient(clientId);
        return ResponseEntity.ok(payments);
    }

   
    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/organization")
    public ResponseEntity<List<PaymentRequestClientResponse>> getPaymentsByOrganization(Principal principal) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        Long orgId = loggedInUser.getOrganization().getOrgId();
        List<PaymentRequestClientResponse> payments = paymentService.getPaymentsByOrganization(orgId);
        return ResponseEntity.ok(payments);
    }
}
