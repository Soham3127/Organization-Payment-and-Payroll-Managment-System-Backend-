package com.aurionpro.test.service;

import com.aurionpro.test.dto.PaymentRequestVendorDto;
import com.aurionpro.test.dto.PaymentResponseVendorDto;

import java.util.List;

public interface PaymentRequestVendorService {

    // Vendor creates payment request
    PaymentResponseVendorDto createPaymentRequest(PaymentRequestVendorDto dto, String userEmail);

    // Get all payments for vendor
//    List<PaymentResponseVendorDto> getPaymentsForVendor(Long vendorId);

    // Get all payments for organization
    List<PaymentResponseVendorDto> getPaymentsForOrganization(Long organizationId);

    // Get pending payments for organization
    List<PaymentResponseVendorDto> getPendingPaymentsForOrganization(Long organizationId);

    // Org approves payment
    PaymentResponseVendorDto approvePaymentOrg(Long paymentId);

    // Org rejects payment with reason
    PaymentResponseVendorDto rejectPaymentOrg(Long paymentId, String reason);

    // Get pending payments for bank
    List<PaymentResponseVendorDto> getPendingPaymentsForBank();

    // Bank approves payment
    PaymentResponseVendorDto approvePaymentBank(Long paymentId);

    // Bank rejects payment with reason
    PaymentResponseVendorDto rejectPaymentBank(Long paymentId, String reason);

    List<PaymentResponseVendorDto> getPaymentsForVendor(String userEmail);

	//Long getOrgIdByEmail(String name);
}
