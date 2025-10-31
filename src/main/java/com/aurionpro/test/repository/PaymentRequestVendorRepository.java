package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.PStatus;
import com.aurionpro.test.entity.PaymentRequestVendor;
import com.aurionpro.test.entity.User;

@Repository
public interface PaymentRequestVendorRepository extends JpaRepository<PaymentRequestVendor, Long> {
    List<PaymentRequestVendor> findByOrganization_OrgId(Long orgId);
    List<PaymentRequestVendor> findByVendor_VendorId(Long vendorId);
	//Optional<PaymentRequestVendor> findByOrganization_OrgIdAndStatus(Long organizationId, PStatus pending);
	List<PaymentRequestVendor> findByStatus(PStatus approved);
	List<PaymentRequestVendor> findByOrganization_OrgIdAndStatus(Long organizationId, PStatus status);
}
