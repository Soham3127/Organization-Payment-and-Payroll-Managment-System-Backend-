package com.aurionpro.test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.ProjectRequestVendor;

@Repository
public interface ProjectVendorRequestRepository extends JpaRepository<ProjectRequestVendor, Long> {
    List<ProjectRequestVendor> findByOrganization_OrgId(Long orgId);
    List<ProjectRequestVendor> findByVendor_VendorId(Long vendorId);
   
}
