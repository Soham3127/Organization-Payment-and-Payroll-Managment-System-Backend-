package com.aurionpro.test.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.ClientRequest;
import com.aurionpro.test.dto.ClientResponse;
import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.Role;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.ClientMapper;
import com.aurionpro.test.repository.ClientRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.RoleRepository;
import com.aurionpro.test.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClientMapper clientMapper;
    private final RoleRepository roleRepository;
    private final EmailService emailService;

//    @Override
//    public ClientResponse registerClient(ClientRequest request) {
//        Organization organization = organizationRepository.findById(request.getOrganizationId())
//                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
//
//        Role role = roleRepository.findByRoleName("CLIENT")
//                .orElseThrow(() -> new ResourceNotFound("Role not exists"));
//
//        User user = User.builder()
//                .email(request.getEmail())
//                .password(passwordEncoder.encode(request.getPassword()))
//                .status(PStatus.ACTIVE.name())
//                .build();
//        user.setRoles(Collections.singleton(role));
//        userRepository.save(user);
//
//        Client client = Client.builder()
//                .clientName(request.getClientName())
//                .email(request.getEmail())
//                .contactNumber(request.getContactNumber())
//                .companyName(request.getCompanyName())
//                .statuss(PStatus.ACTIVE)
//                .user(user)
//                .organization(organization)
//                .build();
//
//        Client savedClient = clientRepository.save(client);
//
//        // -------------------- Send Email --------------------
//        try {
//            String toEmail = savedClient.getEmail();
//            String subject = "Welcome to " + organization.getOrgname();
//            String body = "Hello " + savedClient.getClientName() + ",\n\n"
//                    + "Your account has been successfully created under organization: "
//                    + organization.getOrgname() + ".\n"
//                    + "Your login email: " + savedClient.getEmail() + "\n"
//                    + "Password: " + request.getPassword() + "\n\n"
//                    + "Please change your password after first login.\n\n"
//                    + "Regards,\n" + organization.getOrgname();
//            // Assuming you have an EmailService bean
//            emailService.sendSimpleEmail(toEmail, subject, body);
//        } catch (Exception e) {
//            // Log error but do not fail registration
//            System.err.println("Failed to send email: " + e.getMessage());
//        }
//        // ------------------------------------------------------
//
//        return clientMapper.toResponse(savedClient, request.getPassword());
//    }
    @Override
    @Transactional // Make the method transactional
    public ClientResponse registerClient(ClientRequest request) {
        Organization organization = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Role role = roleRepository.findByRoleName("CLIENT")
                .orElseThrow(() -> new ResourceNotFound("Role 'CLIENT' not exists"));
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists.");
        }

        // 1. Create the User, but DO NOT save it yet.
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(PStatus.ACTIVE.name())
                .build();
        user.setRoles(Collections.singleton(role));

        // 2. Create the Client, also DO NOT save it yet.
        Client client = Client.builder()
                .clientName(request.getClientName())
                .email(request.getEmail())
                .contactNumber(request.getContactNumber())
                .companyName(request.getCompanyName())
                .statuss(PStatus.ACTIVE)
                .organization(organization)
                .build();

        // 3. --- THE CRITICAL FIX: Establish the Bidirectional Link ---
        client.setUser(user); // Set the User on the Client
        user.setClient(client); // Set the Client on the User

        // 4. Now, save the parent entity (User).
        // Because of the cascade settings on the User entity, saving the user
        // should also save the associated client.
        userRepository.save(user);

        // Email sending logic...
        
        return clientMapper.toResponse(client, request.getPassword());
    }
    @Override
    public List<ClientResponse> getClientsByOrganization(Long orgId) {
        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        return clientRepository.findByOrganization(organization)
                .stream()
                .map(client -> clientMapper.toResponse(client, null))
                .collect(Collectors.toList());
    }

    @Override
    public ClientResponse getClientById(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFound("Client not found"));
        return clientMapper.toResponse(client, null);
    }
}
