package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.User;
import com.aurionpro.test.entity.Vendor;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {
    Optional<Vendor> findByVendorEmail(String vendorEmail);
    List<Vendor> findByOrganization_OrgId(Long orgId);
    Optional<Vendor> findByUser(User user);
}
