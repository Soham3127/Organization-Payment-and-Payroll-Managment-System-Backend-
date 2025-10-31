package com.aurionpro.test.mapper;

import com.aurionpro.test.dto.ProjectVendorRequestDto;
import com.aurionpro.test.dto.ProjectVendorResponseDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.ProjectRequestVendor;
import com.aurionpro.test.entity.Vendor;

public class ProjectVendorRequestMapper {

    public static ProjectRequestVendor toEntity(ProjectVendorRequestDto dto, Organization org, Vendor vendor) {
        ProjectRequestVendor request = new ProjectRequestVendor();
        request.setProjectName(dto.getProjectName());
        request.setDescription(dto.getDescription());
      //  request.setQuotedAmount(dto.getAmount());
        request.setStatus(PStatus.REQUESTED);
        request.setOrganization(org);
        request.setVendor(vendor);
        return request;
    }

    public static ProjectVendorResponseDto toDto(ProjectRequestVendor entity) {
        if (entity == null) return null;

        return ProjectVendorResponseDto.builder()
                .projectId(entity.getRequestId())
                .projectName(entity.getProjectName())
                .description(entity.getDescription())
               // .amount(entity.getQuotedAmount())
                .status(entity.getStatus() != null ? entity.getStatus().name() : null)
                .organizationName(entity.getOrganization() != null ? entity.getOrganization().getOrgname() : null)
                .vendorName(entity.getVendor() != null ? entity.getVendor().getVendorName() : null)
                .vendorId(entity.getVendor() != null ? entity.getVendor().getVendorId() : null)
                .build();
    }
}
