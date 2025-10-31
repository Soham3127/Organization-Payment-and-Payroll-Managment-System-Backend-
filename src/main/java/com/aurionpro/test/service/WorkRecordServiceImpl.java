package com.aurionpro.test.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.test.dto.MonthlyWorkRecordRequest;
import com.aurionpro.test.dto.MonthlyWorkRecordResponse;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.MonthlyWorkRecord;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.MonthlyWorkRecordRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WorkRecordServiceImpl implements WorkRecordService {

    private final EmployeeRepository employeeRepository;
    private final MonthlyWorkRecordRepository monthlyWorkRecordRepository;

    @Override
    @Transactional
    public MonthlyWorkRecordResponse markMonthlyHours(MonthlyWorkRecordRequest request) {
        Employee emp = employeeRepository.findById(request.getEmpId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        MonthlyWorkRecord record = monthlyWorkRecordRepository
                .findByEmployee_EmpIdAndMonthAndYear(emp.getEmpId(), request.getMonth(), request.getYear())
                .orElse(MonthlyWorkRecord.builder()
                        .employee(emp)
                        .month(request.getMonth())
                        .year(request.getYear())
                        .totalHoursWorked(0.0)
                        .build());

        record.setTotalHoursWorked(request.getTotalHoursWorked());
        record = monthlyWorkRecordRepository.save(record);

        // Map to response DTO
        return MonthlyWorkRecordResponse.builder()
               // .recordId(record.getId())
                .month(record.getMonth())
                .year(record.getYear())
                .totalHoursWorked(record.getTotalHoursWorked())
                .empId(emp.getEmpId())
                .empName(emp.getName())
                .empStatus(emp.getStatus())
                .accountNumber(emp.getAccountNumber())
                .build();
    }
}
