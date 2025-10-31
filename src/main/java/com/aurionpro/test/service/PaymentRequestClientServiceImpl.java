package com.aurionpro.test.service;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.PaymentRequestClientDTO;
import com.aurionpro.test.dto.PaymentRequestClientResponse;
import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.PaymentRequestClient;
import com.aurionpro.test.entity.ProjectRequest;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.PaymentRequestClientMapper;
import com.aurionpro.test.repository.ClientRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PaymentRequestClientRepository;
import com.aurionpro.test.repository.ProjectRequestRepository;
import com.aurionpro.test.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentRequestClientServiceImpl implements PaymentRequestClientService {

    private final PaymentRequestClientRepository paymentRepo;
    private final ClientRepository clientRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectRequestRepository projectRequestRepository;
    private final PaymentRequestClientMapper paymentMapper;
    private final EmailService emailService;
  private final UserRepository userRepository;
    @Override
    public PaymentRequestClientResponse createPaymentRequest(PaymentRequestClientDTO request,Long orgId) {
        Organization org = organizationRepository.findById(orgId).orElseThrow(()-> new ResourceNotFound("org not found"));
                

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFound("Client not found"));

        ProjectRequest project = projectRequestRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFound("Project not found"));

        // ✅ Validate the project and client belong to this org
        if (!project.getOrganization().getOrgId().equals(org.getOrgId())) {
            throw new ResourceNotFound("Project does not belong to the logged-in organization");
        }
        if (!project.getClient().getClientId().equals(client.getClientId())) {
            throw new ResourceNotFound("Project is not associated with this client");
        }

        PaymentRequestClient payment = PaymentRequestClient.builder()
                .amount(request.getAmount())
                .status(PStatus.PENDING)
                .requestDate(LocalDateTime.now())
                .client(client)
                .organization(org)
                .projectRequest(project)
                .build();

        PaymentRequestClient saved = paymentRepo.save(payment);

        // -------------------- Send Email to Client --------------------
        try {
            String toEmail = client.getEmail();
            String subject = "New Payment Request Created";
            String body = "Hello " + client.getClientName() + ",\n\n"
                    + "A new payment request has been created by your organization '"
                    + org.getOrgname() + "' for project '" 
                    + project.getProjectTitle() + "'.\n"
                    + "Amount: " + payment.getAmount() + "\n"
                    + "Status: " + payment.getStatus() + "\n\n"
                    + "Please login to your account to view details.\n\n"
                    + "Regards,\n" + org.getOrgname();
            emailService.sendSimpleEmail(toEmail, subject, body);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
        // ------------------------------------------------------

        return paymentMapper.toResponse(saved);
    }


//    @Override
//    public PaymentRequestClientResponse approvePayment(Long paymentRequestId) {
//        PaymentRequestClient payment = paymentRepo.findById(paymentRequestId)
//                .orElseThrow(() -> new ResourceNotFound("Payment request not found"));
//        payment.setStatus(PStatus.APPROVED);
//        paymentRepo.save(payment);
//        return paymentMapper.toResponse(payment);
//    }
//
//    @Override
//    public PaymentRequestClientResponse rejectPayment(Long paymentRequestId) {
//        PaymentRequestClient payment = paymentRepo.findById(paymentRequestId)
//                .orElseThrow(() -> new ResourceNotFound("Payment request not found"));
//        payment.setStatus(PStatus.REJECTED);
//        paymentRepo.save(payment);
//        return paymentMapper.toResponse(payment);
//    }

    @Override
    @Transactional // <-- CRITICAL: This makes the whole method a single, safe database transaction
    public PaymentRequestClientResponse approvePayment(Long paymentRequestId, Principal principal) {
        // 1. Authorize the user (same logic as before)
        PaymentRequestClient payment = authorizeClientAction(paymentRequestId, principal);

        // 2. Update the payment status
        payment.setStatus(PStatus.APPROVED);
        paymentRepo.save(payment);

        // 3. Get and update the associated project
        ProjectRequest project = payment.getProjectRequest();
        if (project != null) {
            project.setStatus(PStatus.COMPLETED); // Or whatever status makes sense
            projectRequestRepository.save(project);
        }

        // 4. Map to DTO and return
        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional // <-- CRITICAL
    public PaymentRequestClientResponse rejectPayment(Long paymentRequestId, String reason,Principal principal) {
        // 1. Authorize the user
        PaymentRequestClient payment = authorizeClientAction(paymentRequestId, principal);

        // 2. Update the payment status
        payment.setStatus(PStatus.REJECTED);
        payment.setRemarks(reason);
        paymentRepo.save(payment);

        // 3. Get and update the associated project
        ProjectRequest project = payment.getProjectRequest();
        if (project != null) {
            project.setStatus(PStatus.COMPLETED); // Action is taken, so project is "completed" from org's view
            projectRequestRepository.save(project);
        }

        // 4. Map to DTO and return
        return paymentMapper.toResponse(payment);
    }

    // Helper method to avoid duplicating authorization logic
    private PaymentRequestClient authorizeClientAction(Long paymentId, Principal principal) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found: " + email));

        if (loggedInUser.getClient() == null) {
            throw new SecurityException("User is not a client.");
        }

        PaymentRequestClient payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFound("Payment request not found: " + paymentId));

        if (!payment.getClient().getClientId().equals(loggedInUser.getClient().getClientId())) {
            throw new SecurityException("Client is not authorized to action this payment.");
        }
        return payment;
    }

    @Override
    public List<PaymentRequestClientResponse> getPaymentsByClient(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFound("Client not found"));
        return paymentRepo.findByClient(client)
                .stream()
                .map(paymentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentRequestClientResponse> getPaymentsByOrganization(Long orgId) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
        return paymentRepo.findByOrganization(org)
                .stream()
                .map(paymentMapper::toResponse)
                .collect(Collectors.toList());
    }
}
