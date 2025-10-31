package com.aurionpro.test.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
	List<Organization> findByUser(User user);
    Optional< Organization >findByOrgemail(String orgemail);
    List<Organization> findByStatus(String status);
   
}
