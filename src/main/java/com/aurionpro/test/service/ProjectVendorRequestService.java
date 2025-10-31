package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.dto.ProjectVendorRequestDto;
import com.aurionpro.test.dto.ProjectVendorResponseDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.Vendor;

public interface ProjectVendorRequestService {
    ProjectVendorResponseDto createProjectRequest(ProjectVendorRequestDto dto, Vendor vendor,Organization org);

    List<ProjectVendorResponseDto> getRequestsForVendor(Long vendorId);

    List<ProjectVendorResponseDto> getRequestsForOrganization(Long organizationId);
    
    ProjectVendorResponseDto updateRequestStatus(Long requestId, PStatus status, String vendorEmail);
}
