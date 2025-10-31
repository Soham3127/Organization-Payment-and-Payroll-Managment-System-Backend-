package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.Employee;
import com.aurionpro.test.entity.User;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByOrganizationOrgId(Long orgId);

    // ✅ fixed order: first orgId, then status
    List<Employee> findByOrganizationOrgIdAndStatus(Long orgId, String status);
    
   // Optional<Employee> findByUser_Email(String email);
    
    // ✅ Find employee by associated User entity
    Optional<Employee> findByUser(User user);

    // ✅ Find employee by user email (convenient for current user)
   Optional<Employee> findByUser_Email(String email);
    
    
    //List<Employee> findByOrganizationOrgIdAndStatus(Long orgId, String status);
    

}
