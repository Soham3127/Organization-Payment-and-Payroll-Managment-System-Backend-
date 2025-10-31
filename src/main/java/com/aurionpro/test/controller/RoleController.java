package com.aurionpro.test.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.test.dto.CreateJobRoleRequest;
import com.aurionpro.test.dto.JobRoleResponse;
import com.aurionpro.test.entity.Department;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.DepartmentRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.service.JobRoleService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final JobRoleService roleService;
    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;

    
    @PostMapping
    public ResponseEntity<JobRoleResponse> createRole(@RequestBody CreateJobRoleRequest request, Principal principal) {
        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not exists"));

        JobRoleResponse response = roleService.createRole(request, org);
        return ResponseEntity.ok(response);
    }

  
    @GetMapping("/dept/{deptId}")
    public ResponseEntity<?> getRolesByDepartment(@PathVariable Long deptId, Principal principal) {
        String orgEmail = principal.getName();
        Organization org = organizationRepository.findByOrgemail(orgEmail)
                .orElseThrow(() -> new ResourceNotFound("Organization not exists"));

        Department dept = departmentRepository.findById(deptId)
                .orElseThrow(() -> new ResourceNotFound("Department not found"));

        if (!dept.getOrganization().getOrgId().equals(org.getOrgId())) {
            return ResponseEntity.status(403).body("You are not authorized to view roles of this department");
        }

        List<JobRoleResponse> roles = roleService.getRolesByDept(deptId);
        return ResponseEntity.ok(roles);
    }
}
