package com.aurionpro.test.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.CreateDepartmentRequest;
import com.aurionpro.test.dto.DepartmentResponse;
import com.aurionpro.test.entity.Department;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.DepartmentMapper;
import com.aurionpro.test.repository.DepartmentRepository;
import com.aurionpro.test.repository.OrganizationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final OrganizationRepository organizationRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    public DepartmentResponse createDepartment(CreateDepartmentRequest request,Organization org) {
//        Organization org = organizationRepository.findById(request.g)
//                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Department dept = Department.builder()
                .name(request.getName())
                .organization(org)
                .build();
        departmentRepository.save(dept);

        return departmentMapper.toDepartmentResponse(dept);
    }

    @Override
    public List<DepartmentResponse> getDepartments(Long orgId) {
        List<Department> depts = departmentRepository.findByOrganizationOrgId(orgId);
        return departmentMapper.toResponses(depts);
    }

	
}
