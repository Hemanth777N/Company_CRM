package com.companycrm.service;

import com.companycrm.dto.AddCallUpdateRequest;
import com.companycrm.dto.CreateHrUpdateRequest;
import com.companycrm.dto.HrUpdateDto;
import com.companycrm.entity.Company;
import com.companycrm.entity.HrContact;
import com.companycrm.entity.HrUpdate;
import com.companycrm.entity.User;
import com.companycrm.exception.ResourceNotFoundException;
import com.companycrm.repository.HrContactRepository;
import com.companycrm.repository.HrUpdateRepository;
import com.companycrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class HrUpdateService {

    private final HrUpdateRepository hrUpdateRepository;
    private final HrContactRepository hrContactRepository;
    private final UserRepository userRepository;

    public HrUpdateDto createHrUpdate(CreateHrUpdateRequest request, String currentUserEmail) {
        HrContact hrContact = hrContactRepository.findById(request.getHrContactId())
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + request.getHrContactId()));
        Company company = hrContact.getCompany();

        User createdBy = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        // Any authenticated user can add HR updates — no ownership restriction
        HrUpdate hrUpdate = HrUpdate.builder()
                .updateText(request.getUpdateText())
                .company(company)
                .hrContact(hrContact)
                .createdBy(createdBy)
                .build();

        HrUpdate savedHrUpdate = hrUpdateRepository.save(hrUpdate);
        return mapToDto(savedHrUpdate);
    }

    public HrUpdateDto addCallUpdate(Long hrContactId, AddCallUpdateRequest request, String currentUserEmail) {
        HrContact hrContact = hrContactRepository.findById(hrContactId)
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + hrContactId));
        Company company = hrContact.getCompany();

        User createdBy = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        // Combine the time and the update string into the updateText
        String formattedUpdate = String.format("[%s] %s", request.getTime().toString(), request.getUpdate());

        HrUpdate hrUpdate = HrUpdate.builder()
                .updateText(formattedUpdate)
                .company(company)
                .hrContact(hrContact)
                .createdBy(createdBy)
                // Set the timestamp to combine today's date with the provided time
                .timestamp(LocalDateTime.now().with(request.getTime()).toInstant(ZoneOffset.UTC).toEpochMilli())
                .build();

        HrUpdate savedHrUpdate = hrUpdateRepository.save(hrUpdate);
        return mapToDto(savedHrUpdate);
    }

    @Transactional(readOnly = true)
    public List<HrUpdateDto> getAllHrUpdates() {
        return hrUpdateRepository.findAllByOrderByTimestampDesc()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HrUpdateDto> getLatestUpdates(int limit) {
        return hrUpdateRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, limit))
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HrUpdateDto> getHrUpdatesByCompany(Long companyId) {
        return hrUpdateRepository.findByCompanyIdOrderByTimestampDesc(companyId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HrUpdateDto> getHrUpdatesByHrContact(Long hrContactId) {
        return hrUpdateRepository.findByHrContactIdOrderByTimestampDesc(hrContactId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private HrUpdateDto mapToDto(HrUpdate hrUpdate) {
        return HrUpdateDto.builder()
                .id(hrUpdate.getId())
                .updateText(hrUpdate.getUpdateText())
                .companyId(hrUpdate.getCompany().getId())
                .companyName(hrUpdate.getCompany().getName())
                .hrContactId(hrUpdate.getHrContact().getId())
                .hrName(hrUpdate.getHrContact().getHrName())
                .createdByUserId(hrUpdate.getCreatedBy().getId())
                .createdByName(hrUpdate.getCreatedBy().getFirstName() + " " + hrUpdate.getCreatedBy().getLastName())
                .timestamp(hrUpdate.getTimestamp())
                .build();
    }
}
