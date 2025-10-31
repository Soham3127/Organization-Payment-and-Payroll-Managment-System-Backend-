package com.aurionpro.test.dto;
import java.time.LocalDateTime;

import com.aurionpro.test.entity.PStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectResponseDTO {
    private Long projectId;
    private String projectTitle;
    private String description;
    private Double estimatedAmount;
    private PStatus statuss;
    private LocalDateTime createdAt;
    private String clientName;
    private String organizationName;
    private Long clientId;
}
