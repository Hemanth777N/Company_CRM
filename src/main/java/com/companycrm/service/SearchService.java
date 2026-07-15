package com.companycrm.service;

import com.companycrm.dto.HrContactDto;
import com.companycrm.dto.SearchResponseDto;
import com.companycrm.entity.HrContact;
import com.companycrm.repository.HrContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private final HrContactRepository hrContactRepository;

    public SearchResponseDto search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new SearchResponseDto(List.of());
        }

        List<HrContact> contacts = hrContactRepository.searchHrContacts(keyword);
        
        List<HrContactDto> contactDtos = contacts.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return new SearchResponseDto(contactDtos);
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
}
