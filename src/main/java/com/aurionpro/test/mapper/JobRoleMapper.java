package com.aurionpro.test.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.JobRoleResponse;
import com.aurionpro.test.entity.JobRole;
@Component
public class JobRoleMapper {
	private final ModelMapper modelMapper;

	public JobRoleMapper(ModelMapper modelMapper) {
		super();
		this.modelMapper = modelMapper;
	}
	public JobRoleResponse toJobRoleResponse(JobRole jobRole) {
		JobRoleResponse dto = modelMapper.map(jobRole, JobRoleResponse.class);
		dto.setDeptId(jobRole.getDepartment().getDeptId());
		return dto;
	}
	  public List<JobRoleResponse> toResponses(List<JobRole> roles) {
	        return roles.stream()
	                .map(this::toJobRoleResponse)
	                .collect(Collectors.toList());
	    }
}
