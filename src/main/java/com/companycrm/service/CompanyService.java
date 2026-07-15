package com.companycrm.service;

import com.companycrm.dto.CompanyDto;
import com.companycrm.dto.CreateCompanyRequest;
import com.companycrm.entity.Company;
import com.companycrm.exception.ResourceNotFoundException;
import com.companycrm.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyDto createCompany(CreateCompanyRequest request) {
        Company company = mapToEntity(request);
        Company savedCompany = companyRepository.save(company);
        return mapToDto(savedCompany);
    }

    @Transactional(readOnly = true)
    public CompanyDto getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        return mapToDto(company);
    }

    @Transactional(readOnly = true)
    public List<CompanyDto> getAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public CompanyDto updateCompany(Long id, CreateCompanyRequest request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        company.setName(request.getCompanyName());
        company.setUpdatedAt(System.currentTimeMillis());

        Company updatedCompany = companyRepository.save(company);
        return mapToDto(updatedCompany);
    }

    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        companyRepository.delete(company);
    }

    private CompanyDto mapToDto(Company company) {
        return CompanyDto.builder()
                .id(company.getId())
                .companyName(company.getName())
                .build();
    }

    private Company mapToEntity(CreateCompanyRequest request) {
        return Company.builder()
                .name(request.getCompanyName())
                .build();
    }
}