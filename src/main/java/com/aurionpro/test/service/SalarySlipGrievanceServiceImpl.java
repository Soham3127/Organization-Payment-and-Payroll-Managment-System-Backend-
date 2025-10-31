package com.aurionpro.test.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.GrievanceStatus;
import com.aurionpro.test.entity.SalarySlipGrievance;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.repository.SalarySlipGrievanceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalarySlipGrievanceServiceImpl implements SalarySlipGrievanceService {

    private final SalarySlipGrievanceRepository grievanceRepository;

    @Override
    public SalarySlipGrievance raiseGrievance(Employee employee, int month, int year, String message) {
        SalarySlipGrievance grievance = SalarySlipGrievance.builder()
                .employee(employee)
                .month(month)
                .year(year)
                .message(message)
                .status(GrievanceStatus.PENDING)
                .build();

        return grievanceRepository.save(grievance);
    }

    @Override
    public List<SalarySlipGrievance> getGrievancesByOrganization(Long orgId) {
        return grievanceRepository.findByEmployee_Organization_OrgId(orgId);
    }

    @Override
    public List<SalarySlipGrievance> getGrievancesByEmployee(Long empId) {
        return grievanceRepository.findByEmployee_EmpId(empId);
    }

    @Override
    public SalarySlipGrievance resolveGrievance(Long grievanceId, GrievanceStatus status, String remark) {
        SalarySlipGrievance grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() -> new ResourceNotFound("Grievance not found"));

        grievance.setStatus(status);
        grievance.setRemark(remark);
        return grievanceRepository.save(grievance);
    }
}
