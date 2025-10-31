package com.aurionpro.test.service;

import java.security.Principal;
import java.util.List;

import com.aurionpro.test.dto.PaymentRequestClientDTO;
import com.aurionpro.test.dto.PaymentRequestClientResponse;

public interface PaymentRequestClientService {

    PaymentRequestClientResponse createPaymentRequest(PaymentRequestClientDTO request,Long orgId);

//    PaymentRequestClientResponse approvePayment(Long paymentRequestId);
//
//    PaymentRequestClientResponse rejectPayment(Long paymentRequestId);
    PaymentRequestClientResponse approvePayment(Long paymentRequestId, Principal principal);

    PaymentRequestClientResponse rejectPayment(Long paymentRequestId,String reason, Principal principal);
    List<PaymentRequestClientResponse> getPaymentsByClient(Long clientId);

    List<PaymentRequestClientResponse> getPaymentsByOrganization(Long orgId);
}
