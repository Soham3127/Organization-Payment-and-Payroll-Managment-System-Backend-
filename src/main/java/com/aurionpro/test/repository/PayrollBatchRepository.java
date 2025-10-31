package com.aurionpro.test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aurionpro.test.entity.PayrollBatch;

public interface PayrollBatchRepository extends JpaRepository<PayrollBatch, Long> {
List<PayrollBatch> findByOrganizationOrgId(Long orgId);
//In PayrollBatchRepository.java
List<PayrollBatch> findByStatus(String status);
//List<PayrollBatch> findByOrganizationOrgIdAndYearAndMonth(Long orgId, int year, int month);
List<PayrollBatch> findByOrganizationOrgIdAndYearAndMonth(Long orgId, int year, int month);
}
