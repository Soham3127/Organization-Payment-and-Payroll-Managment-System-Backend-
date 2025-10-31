package com.aurionpro.test.service;

import com.aurionpro.test.dto.ProjectRequestDTO;
import com.aurionpro.test.dto.ProjectResponseDTO;
import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.ProjectRequest;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.ProjectRequestMapper;
import com.aurionpro.test.repository.ClientRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.ProjectRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectRequestServiceImpl implements ProjectRequestService {

    private final ProjectRequestRepository projectRequestRepository;
    private final ClientRepository clientRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectRequestMapper projectMapper;

    @Override
    public ProjectResponseDTO createProjectRequest(ProjectRequestDTO request, Client client,Organization organization) {
       

     

        ProjectRequest project = ProjectRequest.builder()
                .projectTitle(request.getProjectTitle())
                .description(request.getDescription())
                .estimatedAmount(request.getEstimatedAmount())
                .status(PStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .client(client)
                .organization(organization)
                .build();

        ProjectRequest saved = projectRequestRepository.save(project);
        return projectMapper.toDTO(saved);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByClient(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFound("Client not found"));

        return projectRequestRepository.findByClient(client)
                .stream()
                .map(projectMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByOrganization(Long orgId) {
        // optional: keep for admin dashboards if needed later
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        return projectRequestRepository.findByOrganization(org)
                .stream()
                .map(projectMapper::toDTO)
                .collect(Collectors.toList());
    }
}
