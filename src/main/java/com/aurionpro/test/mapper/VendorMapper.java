package com.aurionpro.test.mapper;

import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.VendorRequestDto;
import com.aurionpro.test.dto.VendorResponseDto;
import com.aurionpro.test.entity.Vendor;

@Component
public class VendorMapper {

    public Vendor toEntity(VendorRequestDto dto) {
        Vendor vendor = new Vendor();
        vendor.setVendorName(dto.getVendorName());
        vendor.setVendorEmail(dto.getVendorEmail());
        vendor.setServiceType(dto.getServiceType()); 
        return vendor;
    }

 
    public VendorResponseDto toDto(Vendor vendor) {
        VendorResponseDto dto = new VendorResponseDto();
        dto.setVendorId(vendor.getVendorId());
        dto.setVendorName(vendor.getVendorName());
        dto.setVendorEmail(vendor.getVendorEmail());
        dto.setServiceType(vendor.getServiceType());
        dto.setStatuss(vendor.getStatus());
        dto.setOrganizationId(vendor.getOrganization() != null ? vendor.getOrganization().getOrgId() : null);
        return dto;
    }
}
