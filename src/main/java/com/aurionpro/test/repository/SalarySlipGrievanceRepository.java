package com.aurionpro.test.repository;

import com.aurionpro.test.entity.SalarySlipGrievance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalarySlipGrievanceRepository extends JpaRepository<SalarySlipGrievance, Long> {
    List<SalarySlipGrievance> findByEmployee_Organization_OrgId(Long orgId);
    List<SalarySlipGrievance> findByEmployee_EmpId(Long empId);
}
