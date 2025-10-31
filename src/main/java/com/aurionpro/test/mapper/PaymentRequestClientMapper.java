package com.aurionpro.test.mapper;

import com.aurionpro.test.dto.PaymentRequestClientResponse;
import com.aurionpro.test.entity.PaymentRequestClient;
import org.springframework.stereotype.Component;

@Component
public class PaymentRequestClientMapper {

    public PaymentRequestClientResponse toResponse(PaymentRequestClient payment) {
        PaymentRequestClientResponse dto = new PaymentRequestClientResponse();

        // Map basic fields
        dto.setPaymentRequestId(payment.getPaymentRequestId());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setRemarks(payment.getRemarks());
        dto.setRequestDate(payment.getRequestDate());

        // Map nested client fields
        if (payment.getClient() != null) {
            dto.setClientName(payment.getClient().getClientName()); // explicitly chosen
        }

        // Map nested organization fields
        if (payment.getOrganization() != null) {
            dto.setOrganizationName(payment.getOrganization().getOrgname());
        }

        // Map related project fields
        if (payment.getProjectRequest() != null) {
            dto.setProjectTitle(payment.getProjectRequest().getProjectTitle());
        }

        return dto;
    }
}
