package com.aurionpro.test.service;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.test.config.PdfGenerator;
import com.aurionpro.test.dto.SalarySlipResponse;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.PaymentRecord;
import com.aurionpro.test.entity.SalarySlip;
import com.aurionpro.test.entity.SalarySlipGrievance;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.SalarySlipMapper;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.PaymentRecordRepository;
import com.aurionpro.test.repository.SalarySlipRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalarySlipServiceImpl implements SalarySlipService {

    private final SalarySlipRepository salarySlipRepository;
    private final SalarySlipMapper salarySlipMapper;
    private final EmployeeRepository employeeRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional
    public List<SalarySlipResponse> getSalarySlips(Long empId) {
        List<SalarySlip> slips = salarySlipRepository.findByEmployee_EmpId(empId);

        if (slips.isEmpty()) {
            generateSalarySlipsForEmployee(empId);
            slips = salarySlipRepository.findByEmployee_EmpId(empId);
        }

        for (SalarySlip slip : slips) {
            if (slip.getPdfUrl() == null) {
                Employee emp = slip.getEmployee();

                PaymentRecord payment = paymentRecordRepository.findByEmployeeAndStatus(emp, "SUCCESS").stream()
                        .filter(p -> p.getPayrollBatch().getMonth() == slip.getMonth()
                                && p.getPayrollBatch().getYear() == slip.getYear())
                        .findFirst()
                        .orElse(null);

                if (payment != null) {
                    try {
                        String pdfPath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips");
                        slip.setPdfUrl(pdfPath);
                        salarySlipRepository.save(slip);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        if (slips.isEmpty()) {
            throw new ResourceNotFound("No salary slips found for employee");
        }

        return salarySlipMapper.toResponses(slips);
    }
  

    // Generate salary slips for a specific employee
    private void generateSalarySlipsForEmployee(Long empId) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        List<PaymentRecord> payments = paymentRecordRepository.findByEmployeeAndStatus(emp, "SUCCESS")
                .stream()
                .filter(p -> "APPROVED".equalsIgnoreCase(p.getPayrollBatch().getStatus()))
                .collect(Collectors.toList());

        for (PaymentRecord payment : payments) {
            boolean exists = salarySlipRepository.findByEmployee_EmpId(empId).stream()
                    .anyMatch(slip -> slip.getMonth() == payment.getPayrollBatch().getMonth()
                            && slip.getYear() == payment.getPayrollBatch().getYear());
            if (exists) continue;

            try {
                String pdfPath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips");
                File pdfFile = new File(pdfPath);
                String cloudUrl = cloudinaryService.uploadFile(pdfFile);
                pdfFile.delete();

                SalarySlip slip = SalarySlip.builder()
                        .employee(emp)
                        .month(payment.getPayrollBatch().getMonth())
                        .year(payment.getPayrollBatch().getYear())
                        .pdfUrl(cloudUrl)
                        .build();

                salarySlipRepository.saveAndFlush(slip);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public List<SalarySlipResponse> getMySalarySlips(Authentication auth) {
        String email = auth.getName();
        Employee employee = employeeRepository.findByUser_Email(email)
                .orElseThrow(() -> new ResourceNotFound("Employee not found for user: " + email));

        return getSalarySlips(employee.getEmpId());
    }
}
