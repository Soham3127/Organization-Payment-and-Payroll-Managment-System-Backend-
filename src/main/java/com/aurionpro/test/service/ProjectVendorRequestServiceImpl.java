package com.aurionpro.test.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.test.dto.ProjectVendorRequestDto;
import com.aurionpro.test.dto.ProjectVendorResponseDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.ProjectRequestVendor;
import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.ProjectVendorRequestMapper;
import com.aurionpro.test.repository.ProjectVendorRequestRepository;
import com.aurionpro.test.repository.UserRepository;
import com.aurionpro.test.repository.VendorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectVendorRequestServiceImpl implements ProjectVendorRequestService {

    private final ProjectVendorRequestRepository projectRepo;
    private final VendorRepository vendorRepo;
    private final UserRepository userRepo;

    @Override
    public ProjectVendorResponseDto createProjectRequest(ProjectVendorRequestDto dto, Vendor vendor,Organization org) {
 
      

       
        // Map DTO → Entity
        ProjectRequestVendor request = ProjectVendorRequestMapper.toEntity(dto, org, vendor);

        // Save entity
        ProjectRequestVendor saved = projectRepo.save(request);

        // Map entity → DTO
        return ProjectVendorRequestMapper.toDto(saved);
    }


//    @Override
//    public List<ProjectVendorResponseDto> getRequestsForVendor(Long vendorId) {
//        return projectRepo.findByVendor_VendorId(vendorId)
//                .stream()
//                .map(ProjectVendorRequestMapper::toDto)
//                .collect(Collectors.toList());
//    }
    
 // Inside ProjectVendorRequestServiceImpl.java

    @Override
    public List<ProjectVendorResponseDto> getRequestsForVendor(Long vendorId) {
        // This logic relies entirely on the repository finding the data.
        return projectRepo.findByVendor_VendorId(vendorId) // The method name must be exact
                .stream()
                .map(ProjectVendorRequestMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectVendorResponseDto> getRequestsForOrganization(Long organizationId) {
        return projectRepo.findByOrganization_OrgId(organizationId)
                .stream()
                .map(ProjectVendorRequestMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public ProjectVendorResponseDto updateRequestStatus(Long requestId, PStatus status, String vendorEmail) {
        // 1. Find the request by its ID
        ProjectRequestVendor request = projectRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFound("Service request not found with ID: " + requestId));
        
        // 2. Find the logged-in vendor
        User vendorUser = userRepo.findByEmail(vendorEmail)
                .orElseThrow(() -> new ResourceNotFound("User not found for vendor action"));
        Vendor vendor = vendorUser.getVendor();
        if (vendor == null) {
            throw new SecurityException("User is not a vendor.");
        }
        
        // 3. SECURITY CHECK: Ensure the request belongs to the logged-in vendor
        if (!request.getVendor().getVendorId().equals(vendor.getVendorId())) {
            throw new SecurityException("You are not authorized to update this service request.");
        }

        // 4. Update the status and save
        request.setStatus(status);
        ProjectRequestVendor updatedRequest = projectRepo.save(request);
        
        // Optional: Send an email notification back to the organization
        // emailService.sendSimpleEmail(request.getOrganization().getOrgemail(), ...);
        
        return ProjectVendorRequestMapper.toDto(updatedRequest);
    }

}
