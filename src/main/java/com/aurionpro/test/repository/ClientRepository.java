package com.aurionpro.test.repository;

import com.aurionpro.test.entity.Client;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    
    List<Client> findByOrganization(Organization organization);
    
    Optional<Client> findByUser(User user);
    
    Optional<Client> findByEmail(String email);
   
}
