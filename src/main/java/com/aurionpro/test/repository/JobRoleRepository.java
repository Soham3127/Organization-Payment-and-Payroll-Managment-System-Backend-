package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.JobRole;

@Repository
public interface JobRoleRepository extends JpaRepository<JobRole, Long> {

    List<JobRole> findByDepartmentDeptId(Long deptId);

    Optional<JobRole> findByRoleName(String roleName);

    Optional<JobRole> findByRoleNameAndDepartmentDeptId(String roleName, Long deptId);
}
