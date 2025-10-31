package com.aurionpro.test.mapper;

import java.util.List;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.SalarySlipResponse;
import com.aurionpro.test.entity.SalarySlip;

@Component
public class SalarySlipMapper {
    private final ModelMapper modelMapper;

    public SalarySlipMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public SalarySlipResponse toSalarySlipResponse(SalarySlip slip) {
        SalarySlipResponse dto = modelMapper.map(slip, SalarySlipResponse.class);
        dto.setEmpId(slip.getEmployee().getEmpId());
        return dto;
    }

    public List<SalarySlipResponse> toResponses(List<SalarySlip> slips) {
        return slips.stream()
                .map(this::toSalarySlipResponse)
                .collect(Collectors.toList());
    }
}
