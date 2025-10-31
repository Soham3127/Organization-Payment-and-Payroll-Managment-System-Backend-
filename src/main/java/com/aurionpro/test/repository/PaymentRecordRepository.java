package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.PaymentRecord;

@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
	List<PaymentRecord> findByEmployee_EmpId(Long empId);
    List<PaymentRecord> findByEmployeeAndStatus(Employee employee, String status);
    List<PaymentRecord> findByPayrollBatchBatchId(Long batchId);

    // ✅ Use empId instead of Employee entity to avoid identity issues
    Optional<PaymentRecord> findByEmployee_EmpIdAndMonthAndYearAndStatus(
            Long empId,
            int month,
            int year,
            String status
    );
    Optional<PaymentRecord> findByEmployee_EmpIdAndMonthAndYearAndStatusAndPayrollBatch_Status(
            Long empId,
            int month,
            int year,
            String paymentStatus,
            String batchStatus
    );
}
