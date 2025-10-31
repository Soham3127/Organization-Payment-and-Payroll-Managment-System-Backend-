package com.aurionpro.test.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.test.config.PdfGenerator;
import com.aurionpro.test.dto.InitiatePayrollRequest;
import com.aurionpro.test.dto.PayrollBatchResponse;
import com.aurionpro.test.dto.ProcessedEmployeeResponse;
import com.aurionpro.test.dto.SkippedEmployeeResponse;
import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.MonthlyWorkRecord;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PaymentRecord;
import com.aurionpro.test.entity.PayrollBatch;
import com.aurionpro.test.entity.SalarySlip;
import com.aurionpro.test.exception.ResourceNotFound;
import com.aurionpro.test.mapper.PayrollMapper;
import com.aurionpro.test.repository.EmployeeRepository;
import com.aurionpro.test.repository.MonthlyWorkRecordRepository;
import com.aurionpro.test.repository.OrganizationRepository;
import com.aurionpro.test.repository.PayrollBatchRepository;
import com.aurionpro.test.repository.SalarySlipRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private final PayrollBatchRepository payrollBatchRepository;
    private final OrganizationRepository organizationRepository;
    private final EmployeeRepository employeeRepository;
    private final SalarySlipRepository salarySlipRepository;
    private final MonthlyWorkRecordRepository monthlyWorkRecordRepository;
    private final PayrollMapper payrollMapper;

    private static final double STANDARD_MONTHLY_HOURS = 160.0; // Full month

//    @Override
//    public PayrollBatchResponse initiatePayroll(InitiatePayrollRequest request,Organization org) {
////        Organization org = organizationRepository.findById(request.getOrgId())
////                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
//
//        List<Employee> employees = employeeRepository.findByOrganizationOrgId(org.getOrgId());
//
//        PayrollBatch batch = PayrollBatch.builder()
//                .organization(org)
//                .year(request.getYear())
//                .month(request.getMonth())
//                .batchNumber(request.getBatchNumber())
//                .status("INITIATED")
//                .payments(new ArrayList<>())
//                .build();
//       
//        for (Employee emp : employees) {
//        	 PaymentRecord payment=null;
//            if ("PENDING".equalsIgnoreCase(emp.getStatus())||"REJECTED".equalsIgnoreCase(emp.getStatus())) {
//               // emp.setStatus("UNDER_PROCESS");
//            	payment=PaymentRecord.builder()
//            			.employee(emp)
//            			.payrollBatch(batch)
//            			.status("SKIPPED")
//            			.amount(null)
//            			.month(request.getMonth())
//            			.year(request.getYear())
//            			.build();
//                employeeRepository.save(emp);
//            }
//
//         else {
//                double amount = calculateNetSalary(emp, request.getMonth(), request.getYear());
//                payment = PaymentRecord.builder()
//                        .employee(emp)
//                        .payrollBatch(batch)
//                        .status("SUCCESS")
//                        .amount(amount)
//                        .month(request.getMonth())
//            			.year(request.getYear())
//                        .build();
//            }
//            
//            payment.setPayrollBatch(batch);
//            
//            // 2. Add the child (payment) to the parent's (batch's) list.
//            batch.getPayments().add(payment);
//           // batch.getPayments().add(payment);
//        }
//
//        payrollBatchRepository.save(batch);
//        return populateEmployeeLists(batch);
//    }
//   
    @Override
    @Transactional
    public PayrollBatchResponse initiatePayroll(InitiatePayrollRequest request, Organization org) {
        // --- NEW RULE: Check for existing payroll batches for this month/year ---
        List<PayrollBatch> existingBatches = payrollBatchRepository
                .findByOrganizationOrgIdAndYearAndMonth(org.getOrgId(), request.getYear(), request.getMonth());

        // Check if any non-rejected batch exists
        boolean canInitiate = existingBatches.stream()
                .allMatch(batch -> "REJECTED".equalsIgnoreCase(batch.getStatus()));

        if (!canInitiate) {
            throw new IllegalStateException("A payroll for this month has already been initiated or approved. It can only be re-initiated if the previous one was rejected.");
        }
        
        // --- LOGIC REVERTED: Fetch ALL active employees, not a subset ---
        List<Employee> employees = employeeRepository.findByOrganizationOrgIdAndStatus(org.getOrgId(), "ACTIVE");

        if (employees.isEmpty()) {
            throw new ResourceNotFound("No active employees found in this organization to process payroll.");
        }

        // The batch number can be determined by how many times payroll has been run for this month.
        int newBatchNumber = existingBatches.size() + 1;

        PayrollBatch batch = PayrollBatch.builder()
                .organization(org)
                .year(request.getYear())
                .month(request.getMonth())
                .batchNumber(newBatchNumber)
                .status("INITIATED")
                .payments(new ArrayList<>())
                .build();
       
        for (Employee emp : employees) {
            double amount = calculateNetSalary(emp, request.getMonth(), request.getYear());
            PaymentRecord payment = PaymentRecord.builder()
                    .employee(emp)
                    .payrollBatch(batch)
                    .status("SUCCESS")
                    .amount(amount)
                    .month(request.getMonth())
                    .year(request.getYear())
                    .build();
            
            payment.setPayrollBatch(batch);
            batch.getPayments().add(payment);
        }

        payrollBatchRepository.save(batch);
        return populateEmployeeLists(batch);
    }

    @Override
    @Transactional
    public PayrollBatchResponse approveBatch(Long batchId) {
        PayrollBatch batch = payrollBatchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFound("Batch not found"));

        batch.setStatus("APPROVED");
        payrollBatchRepository.save(batch);

        for (PaymentRecord payment : batch.getPayments()) {
            if (!"SUCCESS".equalsIgnoreCase(payment.getStatus())) continue;

            Employee emp = payment.getEmployee();
            emp.setStatus("ACTIVE");
            employeeRepository.save(emp);

            boolean exists = salarySlipRepository.findByEmployee_EmpId(emp.getEmpId())
                    .stream()
                    .anyMatch(slip -> slip.getMonth() == batch.getMonth()
                                   && slip.getYear() == batch.getYear());

            if (exists) continue;

            try {
                String pdfPath = PdfGenerator.generateSalarySlipPdf(emp, payment, "salary_slips");

                SalarySlip slip = SalarySlip.builder()
                        .employee(emp)
                        .month(batch.getMonth())
                        .year(batch.getYear())
                        .pdfUrl(pdfPath) // store local path
                        .build();

                salarySlipRepository.save(slip);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return populateEmployeeLists(batch);
    }

    private Double calculateNetSalary(Employee emp, int month, int year) {
        if (emp.getJobRole() == null) return 0.0;

        double basic = emp.getJobRole().getBasicSalary() != null ? emp.getJobRole().getBasicSalary() : 0;
        double hra = emp.getJobRole().getHra() != null ? emp.getJobRole().getHra() : 0;
        double da = emp.getJobRole().getDa() != null ? emp.getJobRole().getDa() : 0;
        double allowances = emp.getJobRole().getAllowances() != null ? emp.getJobRole().getAllowances() : 0;
        double pf = emp.getJobRole().getPf() != null ? emp.getJobRole().getPf() : 0;

        double fullSalary = basic + hra + da + allowances - pf;

        double totalHoursWorked = monthlyWorkRecordRepository
                .findByEmployee_EmpIdAndMonthAndYear(emp.getEmpId(), month, year)
                .map(MonthlyWorkRecord::getTotalHoursWorked)
                .orElse(0.0);

        double proportion = totalHoursWorked / STANDARD_MONTHLY_HOURS;
        return fullSalary * Math.min(proportion, 1.0);
    }

    @Override
    public PayrollBatchResponse rejectBatch(Long batchId ,String reason) {
        PayrollBatch batch = payrollBatchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFound("Batch not found"));
        batch.setStatus("REJECTED");
        batch.setRemarks(reason); 
        payrollBatchRepository.save(batch);
        return populateEmployeeLists(batch);
    }
    @Override
    public PayrollBatchResponse getBatchByOrg(Long batchId, Long orgId) {
        PayrollBatch batch = payrollBatchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFound("Batch not found"));

        if (!batch.getOrganization().getOrgId().equals(orgId)) {
            throw new ResourceNotFound("You are not authorized to view this batch");
        }

        return populateEmployeeLists(batch);
    }


    @Override
    public List<PayrollBatchResponse> getPayrollBatches(Long orgId) {
        List<PayrollBatch> batches = payrollBatchRepository.findByOrganizationOrgId(orgId);
        List<PayrollBatchResponse> responses = new ArrayList<>();
        for (PayrollBatch batch : batches) {
            responses.add(populateEmployeeLists(batch));
        }
        return responses;
    }

    @Override
    public PayrollBatchResponse getBatchRecords(Long batchId) {
        PayrollBatch batch = payrollBatchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFound("Batch not found"));
        return populateEmployeeLists(batch);
    }

    private PayrollBatchResponse populateEmployeeLists(PayrollBatch batch) {
        List<ProcessedEmployeeResponse> processed = new ArrayList<>();
        List<SkippedEmployeeResponse> skipped = new ArrayList<>();

        for (PaymentRecord payment : batch.getPayments()) {
            if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                processed.add(ProcessedEmployeeResponse.builder()
                        .empId(payment.getEmployee().getEmpId())
                        .name(payment.getEmployee().getName())
                        .netSalary(payment.getAmount())
                        .kycDocumentUrl(payment.getEmployee().getKycDocumentUrl())
                        .build());
            } else if ("SKIPPED".equalsIgnoreCase(payment.getStatus())) {
                skipped.add(SkippedEmployeeResponse.builder()
                        .empId(payment.getEmployee().getEmpId())
                        .name(payment.getEmployee().getName())
                        .reason("Pending status")
                        .kycDocumentUrl(payment.getEmployee().getKycDocumentUrl())
                        .build());
            }
        }
        

        PayrollBatchResponse response = payrollMapper.toResponse(batch);
        response.setProcessedEmployees(processed);
        response.setSkippedEmployees(skipped);
        return response;
    }
}
