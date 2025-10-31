package com.aurionpro.test.mapper;

import com.aurionpro.test.dto.PaymentRequestVendorDto;
import com.aurionpro.test.dto.PaymentResponseVendorDto;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PaymentRequestVendor;
import com.aurionpro.test.entity.Vendor;
import com.aurionpro.test.entity.PStatus;

public class PaymentRequestVendorMapper {

    public static PaymentRequestVendor toEntity(PaymentRequestVendorDto dto, Organization org, Vendor vendor) {
        PaymentRequestVendor request = new PaymentRequestVendor();
        request.setAmount(dto.getAmount());
        request.setPurpose(dto.getPurpose());
        request.setStatus(PStatus.PENDING); // initially pending
        request.setOrganization(org);
        request.setVendor(vendor);
        return request;
    }

//    public static PaymentResponseVendorDto toDto(PaymentRequestVendor entity) {
//        return PaymentResponseVendorDto.builder()
//                .paymentId(entity.getPaymentId())
//                .amount(entity.getAmount())
//                .purpose(entity.getPurpose())
//                .statuss(entity.getStatus())
//                .organizationId(entity.getOrganization() != null ? entity.getOrganization().getOrgId() : null)
//                .vendorId(entity.getVendor() != null ? entity.getVendor().getVendorId() : null)
//                //.reason(entity.getReason())
//                .build();
//    }
    public static PaymentResponseVendorDto toDto(PaymentRequestVendor entity) {
        if (entity == null) return null;
        
        PaymentResponseVendorDto dto = new PaymentResponseVendorDto();
        dto.setPaymentId(entity.getPaymentId());
        dto.setAmount(entity.getAmount());
        dto.setPurpose(entity.getPurpose());
        dto.setStatuss(entity.getStatus());
        dto.setOrganizationId(entity.getOrganization() != null ? entity.getOrganization().getOrgId() : null);
        dto.setVendorId(entity.getVendor() != null ? entity.getVendor().getVendorId() : null);
        dto.setReason(entity.getReason());
        // THE FIX: The reason is not stored on the entity, so it won't be here.
        // We will handle it in the service layer. This method is fine as is for GET requests.
        
        return dto;
    }
}
