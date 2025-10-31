package com.aurionpro.test.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.DepartmentResponse;
import com.aurionpro.test.entity.Department;
@Component
public class DepartmentMapper {
	private final ModelMapper modelMapper;

	public DepartmentMapper(ModelMapper modelMapper) {
		super();
		this.modelMapper = modelMapper;
	}
	public DepartmentResponse toDepartmentResponse(Department dept) {
		DepartmentResponse dto= modelMapper.map(dept, DepartmentResponse.class);
		dto.setOrgId(dept.getOrganization().getOrgId());
		return dto;
	}
	 public List<DepartmentResponse> toResponses(List<Department> departments) {
	        return departments.stream()
	                .map(this::toDepartmentResponse)
	                .collect(Collectors.toList());
	    }
}
