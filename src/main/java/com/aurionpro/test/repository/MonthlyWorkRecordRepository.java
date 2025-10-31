package com.aurionpro.test.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.MonthlyWorkRecord;

@Repository
public interface MonthlyWorkRecordRepository extends JpaRepository<MonthlyWorkRecord, Long> {
    Optional<MonthlyWorkRecord> findByEmployee_EmpIdAndMonthAndYear(Long empId, int month, int year);
}
