package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.ClientRequest;
import com.aurionpro.test.dto.ClientResponse;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.service.ClientService;
import com.aurionpro.test.service.EmailService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final UserRepository userRepository;

   
    private final EmailService emailService;
//    @PostMapping("/register")
//    public ResponseEntity<ClientResponse> registerClient(Principal principal,
//                                                         @RequestBody ClientRequest request) {
//
//     
//        String email = principal.getName();
//        User loggedInUser = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//      
//        request.setOrganizationId(loggedInUser.getOrganization().getOrgId());
//
//       
//        ClientResponse response = clientService.registerClient(request);
//
//      
//        try {
//            String subject = "Welcome to " + loggedInUser.getOrganization().getOrgname() + "!";
//            String body = "Hello " + response.getClientName() + ",\n\n" +
//                          "Your client account has been successfully registered under " +
//                          loggedInUser.getOrganization().getOrgname() + ".\n" +
//                          "your password is" +response.getPassword()+
//                          "You can now access our services and start working with us.\n\n" +
//                          "Best Regards,\n" +
//                          loggedInUser.getOrganization().getOrgname() + " Team";
//
//            emailService.sendSimpleEmail(response.getEmail(), subject, body);
//        } catch (Exception e) {
//            System.err.println("Failed to send registration email: " + e.getMessage());
//        }
//
//      
//        return ResponseEntity.ok(response);
//    }
    
    @PostMapping("/register")
    public ResponseEntity<ClientResponse> registerClient(
            Principal principal,
            @RequestBody ClientRequest request) {

        // 1️⃣ Logged-in user who is registering the client
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2️⃣ Assign org to request
        request.setOrganizationId(loggedInUser.getOrganization().getOrgId());

        // 3️⃣ Register client
        ClientResponse response = clientService.registerClient(request);

        // 4️⃣ Send welcome email to client
        try {
            if (response.getEmail() == null || response.getEmail().isEmpty()) {
                System.err.println("⚠️ Client email is null or empty — skipping email.");
            } else {
                String subject = "Welcome to " + loggedInUser.getOrganization().getOrgname() + "!";

                String body = String.format(
                        "Hello %s,\n\n" +
                        "Your client account has been successfully registered under %s.\n\n" +
                        "Your temporary password is: %s\n\n" +
                        "You can now access our services and start working with us.\n\n" +
                        "Best Regards,\n%s Team",
                        response.getClientName(),
                        loggedInUser.getOrganization().getOrgname(),
                        response.getPassword(),
                        loggedInUser.getOrganization().getOrgname()
                );

                System.out.println("📧 Sending registration email to: " + response.getEmail());
                emailService.sendSimpleEmail(response.getEmail(), subject, body);
                System.out.println("yeahh");
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to send registration email: " + e.getMessage());
            e.printStackTrace();
        }

        // 5️⃣ Return response
        return ResponseEntity.ok(response);
    }



    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/organization")
    public ResponseEntity<List<ClientResponse>> getClientsByOrganization(Principal principal) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long orgId = loggedInUser.getOrganization().getOrgId();
        List<ClientResponse> clients = clientService.getClientsByOrganization(orgId);
        return ResponseEntity.ok(clients);
    }

    @PreAuthorize("hasRole('ORG_ADMIN')")
    @GetMapping("/{clientId}")
    public ResponseEntity<ClientResponse> getClientById(Principal principal, 
                                                        @PathVariable Long clientId) {
        String email = principal.getName();
        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ClientResponse client = clientService.getClientById(clientId);

        if (!client.getOrganizationId().equals(loggedInUser.getOrganization().getOrgId())) {
            return ResponseEntity.status(403).build();
        }


        return ResponseEntity.ok(client);
    }
}
