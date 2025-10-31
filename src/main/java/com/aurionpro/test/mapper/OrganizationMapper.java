package com.aurionpro.test.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.OrganizationResponse;
import com.aurionpro.test.dto.PendingOrganizationResponse;
import com.aurionpro.test.entity.Organization;

@Component
public class OrganizationMapper {
    private final ModelMapper modelMapper;

    public OrganizationMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public OrganizationResponse toOrganizationResponse(Organization org) {
        OrganizationResponse dto = modelMapper.map(org, OrganizationResponse.class);
        dto.setEmail(org.getOrgemail());
        dto.setKycUrl(org.getKycDocumentUrl());
        return dto;
    }

    public PendingOrganizationResponse toPendingOrganizationResponse(Organization org) {
        PendingOrganizationResponse dto = modelMapper.map(org, PendingOrganizationResponse.class);
        dto.setEmail(org.getOrgemail());
        dto.setKycUrl(org.getKycDocumentUrl());
        return dto;
    }
}
