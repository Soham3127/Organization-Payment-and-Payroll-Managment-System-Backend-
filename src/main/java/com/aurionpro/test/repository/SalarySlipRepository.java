package com.aurionpro.test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.SalarySlip;

@Repository
public interface SalarySlipRepository extends JpaRepository<SalarySlip, Long>{
List<SalarySlip> findByEmployee(Employee employee);
//List<SalarySlip> findByPayrollRecord_RecordId(Long recordId);
List<SalarySlip> findByEmployee_EmpId(Long empId);

}
