package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.Department;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findByOrganizationOrgId(Long orgId);

    Optional<Department> findByName(String name);

    Optional<Department> findByNameAndOrganizationOrgId(String name, Long orgId);
}
