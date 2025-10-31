package com.aurionpro.test.mapper;

import java.util.Collections; // Import this
import java.util.List;
import java.util.Optional; // Import this
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.dto.ProcessedEmployeeResponse;
import com.aurionpro.test.dto.SkippedEmployeeResponse;
import com.aurionpro.test.entity.PaymentRecord;
import com.aurionpro.test.entity.PayrollBatch;

@Component
public class PayrollMapper {

    private final ModelMapper modelMapper;

    public PayrollMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public PayrollBatchResponse toResponse(PayrollBatch batch) {
        if (batch == null) {
            return null;
        }
    
        PayrollBatchResponse dto = modelMapper.map(batch, PayrollBatchResponse.class);

      
        List<PaymentRecord> payments = Optional.ofNullable(batch.getPayments())
                                               .orElse(Collections.emptyList());

       
        dto.setProcessedEmployees(payments.stream()
                .filter(p -> p != null && "SUCCESS".equalsIgnoreCase(p.getStatus()) && p.getEmployee() != null)
                .map(this::toProcessedEmployeeResponse)
                .collect(Collectors.toList()));

      
        dto.setSkippedEmployees(payments.stream()
                .filter(p -> p != null && "SKIPPED".equalsIgnoreCase(p.getStatus()) && p.getEmployee() != null)
                .map(this::toSkippedEmployeeResponse)
                .collect(Collectors.toList()));

        return dto;
    }

    private ProcessedEmployeeResponse toProcessedEmployeeResponse(PaymentRecord record) {
        return ProcessedEmployeeResponse.builder()
                .empId(record.getEmployee().getEmpId())
                .name(record.getEmployee().getName())
                .netSalary(record.getAmount())
                .build();
    }

    private SkippedEmployeeResponse toSkippedEmployeeResponse(PaymentRecord record) {
        return SkippedEmployeeResponse.builder()
                .empId(record.getEmployee().getEmpId())
                .name(record.getEmployee().getName())
                
                .reason("Pending status") 
                .build();
    }
}