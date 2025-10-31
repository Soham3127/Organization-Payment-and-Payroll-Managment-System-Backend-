package com.aurionpro.test.repository;

import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.ProjectRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRequestRepository extends JpaRepository<ProjectRequest, Long> {
    
    List<ProjectRequest> findByClient(Client client);
    
    List<ProjectRequest> findByOrganization(Organization organization);
}
