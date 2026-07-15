package com.companycrm.repository;

import com.companycrm.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByRegistrationNumber(String registrationNumber);

    List<Company> findByActive(Boolean active);

    List<Company> findByNameContainingIgnoreCase(String name);
    
    Optional<Company> findByName(String name);
}