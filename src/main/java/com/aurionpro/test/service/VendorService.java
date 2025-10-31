package com.aurionpro.test.service;

import java.util.List;
import com.aurionpro.test.dto.VendorRequestDto;
import com.aurionpro.test.dto.VendorResponseDto;

public interface VendorService {
    VendorResponseDto registerVendor(VendorRequestDto requestDto);
    List<VendorResponseDto> getAllVendorsByOrganization(Long organizationId);
    VendorResponseDto getVendorById(Long vendorId);
}
