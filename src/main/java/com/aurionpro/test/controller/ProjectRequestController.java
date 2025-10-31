package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.ProjectRequestDTO;
import com.aurionpro.test.dto.ProjectResponseDTO;
import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.ClientRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.service.EmailService;
import com.aurionpro.test.service.ProjectRequestService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectRequestController {

	private final ProjectRequestService projectService;
	private final UserRepository userRepository;
	private final ClientRepository clientRepository;
private final EmailService emailService;
	
@PreAuthorize("hasRole('CLIENT')")
@PostMapping("/create")
public ResponseEntity<ProjectResponseDTO> createProject(Principal principal,
                                                        @RequestBody ProjectRequestDTO request) {
 
    String email = principal.getName();
    Client client = clientRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFound("Client not found"));

   
    Organization org = client.getOrganization();
    if (org == null)
        throw new IllegalArgumentException("Organization not exists");

  
    ProjectResponseDTO response = projectService.createProjectRequest(request, client, org);

 
    try {
        String subject = "New Project Request from Client: " + client.getClientName();

        String body = String.format(
                "Dear %s,\n\n" +
                "Your client %s has just created a new project request.\n\n" +
                "Project Title: %s\n" +
                "Description: %s\n\n" +
                "Please log in to your dashboard to review and process this request.\n\n" +
                "Best Regards,\n" +
                "Project Management Portal",
                org.getOrgname(),
                client.getClientName(),
                response.getProjectTitle(),
                response.getDescription() != null ? response.getDescription() : "No description provided"
        );

       
        if (org.getOrgemail() != null && !org.getOrgemail().isEmpty()) {
            emailService.sendSimpleEmail(org.getOrgemail(), subject, body);
        } else {
            System.err.println("Organization email not available — skipping email notification.");
        }

    } catch (Exception e) {
        System.err.println("Failed to send organization notification email: " + e.getMessage());
    }

  
    return ResponseEntity.ok(response);
}


	
	@PreAuthorize("hasRole('CLIENT')")
	@GetMapping("/my-projects")
	public ResponseEntity<List<ProjectResponseDTO>> getProjectsByClient(Principal principal) {
		String email = principal.getName();
		User loggedInUser = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFound("User not found"));

		if (loggedInUser.getClient() == null) {
			return ResponseEntity.status(403).build();
		}

		Long clientId = loggedInUser.getClient().getClientId();
		List<ProjectResponseDTO> projects = projectService.getProjectsByClient(clientId);
		return ResponseEntity.ok(projects);
	}
	
	@PreAuthorize("hasRole('ORG_ADMIN')")
	@GetMapping("/organization")
	public ResponseEntity<List<ProjectResponseDTO>> getProjectsByOrganization(Principal principal) {
	    String email = principal.getName();
	    User loggedInUser = userRepository.findByEmail(email)
	            .orElseThrow(() -> new ResourceNotFound("User not found"));
	    Long orgId = loggedInUser.getOrganization().getOrgId();
	    List<ProjectResponseDTO> projects = projectService.getProjectsByOrganization(orgId);
	    return ResponseEntity.ok(projects);
	}
}
