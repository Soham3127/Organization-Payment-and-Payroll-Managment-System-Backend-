package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.dto.CreateJobRoleRequest;
import com.aurionpro.test.dto.JobRoleResponse;
import com.aurionpro.test.entity.Organization;

public interface JobRoleService {
	  JobRoleResponse createRole(CreateJobRoleRequest request,Organization org);
	    List<JobRoleResponse> getRolesByDept(Long deptId);
}
