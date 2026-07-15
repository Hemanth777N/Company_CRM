package com.companycrm.service;

import com.companycrm.dto.CreateHrContactRequest;
import com.companycrm.dto.HrContactDto;
import com.companycrm.entity.Company;
import com.companycrm.entity.HrContact;
import com.companycrm.exception.ResourceNotFoundException;
import com.companycrm.repository.CompanyRepository;
import com.companycrm.repository.HrContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class HrContactService {

    private final HrContactRepository hrContactRepository;
    private final CompanyRepository companyRepository;

    public HrContactDto createHrContact(Long companyId, CreateHrContactRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));

        HrContact hrContact = mapToEntity(request, company);
        HrContact savedHrContact = hrContactRepository.save(hrContact);
        return mapToDto(savedHrContact);
    }

    @Transactional(readOnly = true)
    public HrContactDto getHrContactById(Long id) {
        HrContact hrContact = hrContactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + id));
        return mapToDto(hrContact);
    }

    @Transactional(readOnly = true)
    public List<HrContactDto> getAllHrContacts() {
        return hrContactRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<HrContactDto> getHrContactsByCompanyId(Long companyId) {
        return hrContactRepository.findByCompanyId(companyId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public HrContactDto updateHrContact(Long id, CreateHrContactRequest request) {
        HrContact hrContact = hrContactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + id));

        hrContact.setHrName(request.getHrName());
        hrContact.setEmail(request.getEmail());
        hrContact.setMobile(request.getMobile());
        hrContact.setLinkedin(request.getLinkedin());
        hrContact.setUpdatedAt(System.currentTimeMillis());

        HrContact updatedHrContact = hrContactRepository.save(hrContact);
        return mapToDto(updatedHrContact);
    }

    public void deleteHrContact(Long id) {
        HrContact hrContact = hrContactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + id));
        hrContactRepository.delete(hrContact);
    }

    private HrContactDto mapToDto(HrContact hrContact) {
        return HrContactDto.builder()
                .id(hrContact.getId())
                .hrName(hrContact.getHrName())
                .email(hrContact.getEmail())
                .mobile(hrContact.getMobile())
                .linkedin(hrContact.getLinkedin())
                .companyId(hrContact.getCompany().getId())
                .build();
    }

    private HrContact mapToEntity(CreateHrContactRequest request, Company company) {
        return HrContact.builder()
                .hrName(request.getHrName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .linkedin(request.getLinkedin())
                .company(company)
                .build();
    }
}