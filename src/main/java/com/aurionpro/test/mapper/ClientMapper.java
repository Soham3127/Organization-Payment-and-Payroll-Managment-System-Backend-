package com.aurionpro.test.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.ClientResponse;
import com.aurionpro.test.entity.Client;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClientMapper {

    private final ModelMapper modelMapper;

    public ClientResponse toResponse(Client client, String rawPassword) {
        ClientResponse dto = modelMapper.map(client, ClientResponse.class);

       
        if (client.getOrganization() != null) {
            dto.setOrganizationId(client.getOrganization().getOrgId());
            dto.setOrganizationName(client.getOrganization().getOrgname());
        }

        dto.setPassword(rawPassword); 
        return dto;
    }
}
