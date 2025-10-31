package com.aurionpro.test.mapper;

import com.aurionpro.test.dto.ProjectResponseDTO;
import com.aurionpro.test.entity.ProjectRequest;
import org.springframework.stereotype.Component;

@Component
public class ProjectRequestMapper {

    public ProjectResponseDTO toDTO(ProjectRequest project) {
        return ProjectResponseDTO.builder()
                .projectId(project.getProjectId())
                .projectTitle(project.getProjectTitle())
                .description(project.getDescription())
                .estimatedAmount(project.getEstimatedAmount())
                .statuss(project.getStatus())
                .createdAt(project.getCreatedAt())
                .clientId(project.getClient() != null ? project.getClient().getClientId() : null)
                .clientName(project.getClient() != null ? project.getClient().getClientName() : null)
                .organizationName(project.getOrganization() != null ? project.getOrganization().getOrgname() : null)
                .build();
    }
}
