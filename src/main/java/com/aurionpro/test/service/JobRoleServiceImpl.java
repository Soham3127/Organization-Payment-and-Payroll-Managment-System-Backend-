package com.aurionpro.test.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.aurionpro.test.dto.CreateJobRoleRequest;
import com.aurionpro.test.dto.JobRoleResponse;
import com.aurionpro.test.entity.Department;
import com.aurionpro.test.entity.JobRole;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.JobRoleMapper;
import com.aurionpro.test.repository.DepartmentRepository;
import com.aurionpro.test.repository.JobRoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobRoleServiceImpl implements JobRoleService {

    private final JobRoleRepository jobRoleRepository;
    private final DepartmentRepository departmentRepository;
    private final JobRoleMapper jobRoleMapper;

    @Override
    public JobRoleResponse createRole(CreateJobRoleRequest request,Organization org) {
        Department dept = departmentRepository
                .findByNameAndOrganizationOrgId(request.getDeptName(),org.getOrgId())
                .orElseThrow(() -> new ResourceNotFound("Department not found in org"));

        JobRole role = JobRole.builder()
                .department(dept)
                .roleName(request.getName())
                .basicSalary(request.getBasicSalary())
                .hra(request.getHra())
                .da(request.getDa())
                .pf(request.getPf())
                .allowances(request.getAllowances())
                .build();

        jobRoleRepository.save(role);
        return jobRoleMapper.toJobRoleResponse(role);
    }

    @Override
    public List<JobRoleResponse> getRolesByDept(Long deptId) {
        List<JobRole> roles = jobRoleRepository.findByDepartmentDeptId(deptId);
        return jobRoleMapper.toResponses(roles);
    }
}
