package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.dto.CreateDepartmentRequest;
import com.aurionpro.test.dto.DepartmentResponse;
import com.aurionpro.test.entity.Organization;

public interface DepartmentService {
	  DepartmentResponse createDepartment(CreateDepartmentRequest request,Organization org);
	    List<DepartmentResponse> getDepartments(Long orgId);
}
