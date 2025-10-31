package com.aurionpro.test.service;

import java.util.List;

import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.GrievanceStatus;
import com.aurionpro.test.entity.SalarySlipGrievance;

public interface SalarySlipGrievanceService {

    SalarySlipGrievance raiseGrievance(Employee employee, int month, int year, String message);

    List<SalarySlipGrievance> getGrievancesByOrganization(Long orgId);

    List<SalarySlipGrievance> getGrievancesByEmployee(Long empId);

    SalarySlipGrievance resolveGrievance(Long grievanceId, GrievanceStatus status, String remark);
}
