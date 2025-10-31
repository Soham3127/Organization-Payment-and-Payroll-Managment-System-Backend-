package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.dto.ProjectRequestDTO;
import com.aurionpro.test.dto.ProjectResponseDTO;
import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;

public interface ProjectRequestService {
    ProjectResponseDTO createProjectRequest(ProjectRequestDTO request,Client client,Organization organization);

    List<ProjectResponseDTO> getProjectsByClient(Long clientId);

    List<ProjectResponseDTO> getProjectsByOrganization(Long orgId);
}
