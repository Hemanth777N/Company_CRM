package com.companycrm.service;

import com.companycrm.dto.BulkCompanyHrRequest;
import com.companycrm.entity.Company;
import com.companycrm.entity.HrContact;
import com.companycrm.repository.CompanyRepository;
import com.companycrm.repository.HrContactRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkUploadService {

    private static final Logger logger = LoggerFactory.getLogger(BulkUploadService.class);

    private final CompanyRepository companyRepository;
    private final HrContactRepository hrContactRepository;

    @Transactional
    public void bulkCreateCompanyAndHr(List<BulkCompanyHrRequest> requests) {
        for (BulkCompanyHrRequest request : requests) {
            
            Optional<Company> existingCompany = companyRepository.findByName(request.getCompanyName());
            
            if (existingCompany.isPresent()) {
                logger.info("Skipping company creation for '{}' as it already exists.", request.getCompanyName());
                continue; // Skip this entry completely if company exists
            }

            // Create and save the company
            Company company = Company.builder()
                    .name(request.getCompanyName())
                    .build();
            Company savedCompany = companyRepository.save(company);

            // Create and save the HR contact, assuming one HR per company
            HrContact hrContact = HrContact.builder()
                    .hrName(request.getHrName())
                    .email(request.getEmail())
                    .mobile(request.getContactNumber())
                    .linkedin(request.getLinkedinUrl())
                    .company(savedCompany)
                    .build();
            hrContactRepository.save(hrContact);
        }
    }
}