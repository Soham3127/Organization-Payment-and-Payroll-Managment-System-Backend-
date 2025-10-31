package com.aurionpro.test.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRequestDTO {
    private String projectTitle;
    private String description;
    private Double estimatedAmount;
  //  private Long clientId;
    //private Long organizationId;
}
