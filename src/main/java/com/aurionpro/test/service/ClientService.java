package com.aurionpro.test.service;

import com.aurionpro.test.dto.ClientRequest;
import com.aurionpro.test.dto.ClientResponse;

import java.util.List;

public interface ClientService {
    ClientResponse registerClient(ClientRequest request);

    List<ClientResponse> getClientsByOrganization(Long orgId);

    ClientResponse getClientById(Long clientId);
}
