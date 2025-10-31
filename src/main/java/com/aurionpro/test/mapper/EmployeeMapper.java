package com.aurionpro.test.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.BulkEmployeeResponse;
import com.aurionpro.test.dto.EmployeeResponse;
import com.aurionpro.test.entity.Employee;
@Component
public class EmployeeMapper {

    private final ModelMapper modelMapper;

    public EmployeeMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public EmployeeResponse toEmployeeResponse(Employee emp) {
        EmployeeResponse dto = modelMapper.map(emp, EmployeeResponse.class);
        if (emp.getUser() != null) dto.setEmail(emp.getUser().getEmail());
        return dto;
    }

    public BulkEmployeeResponse toBulkEmployeeResponse(Employee emp) {
        return BulkEmployeeResponse.builder()
                .empId(emp.getEmpId())
                .name(emp.getName())
                .status(emp.getStatus())
                .build();
    }
}
