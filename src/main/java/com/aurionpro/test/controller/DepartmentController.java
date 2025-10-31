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

import com.aurionpro.test.dto.CreateDepartmentRequest;
import com.aurionpro.test.dto.DepartmentResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.service.DepartmentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;
    private final OrganizationRepository organizationRepository;

    @PostMapping
    public ResponseEntity< DepartmentResponse > createDepartment2(@RequestBody CreateDepartmentRequest request,Principal principal) {
        String email=principal.getName();
        Organization org=organizationRepository.findByOrgemail(email).orElseThrow(()-> new ResourceNotFound("Org not exists"));
    	
    	DepartmentResponse response = departmentService.createDepartment(request,org);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-departments")
    public ResponseEntity<List<DepartmentResponse>> getDepartmentsForLoggedInOrg(Principal principal) {
        String email = principal.getName();
        Organization org = organizationRepository.findByOrgemail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not exists"));

      
        List<DepartmentResponse> departments = departmentService.getDepartments(org.getOrgId());
        return ResponseEntity.ok(departments);
    }
}
