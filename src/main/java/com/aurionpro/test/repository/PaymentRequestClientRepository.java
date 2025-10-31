package com.aurionpro.test.repository;

import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.PaymentRequestClient;
import com.aurionpro.test.entity.ProjectRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRequestClientRepository extends JpaRepository<PaymentRequestClient, Long> {
    
    List<PaymentRequestClient> findByClient(Client client);
    
    List<PaymentRequestClient> findByOrganization(Organization organization);
    
    List<PaymentRequestClient> findByProjectRequest(ProjectRequest projectRequest);
}
