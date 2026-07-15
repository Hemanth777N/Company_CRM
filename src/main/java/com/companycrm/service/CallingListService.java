package com.companycrm.service;

import com.companycrm.dto.AddCallUpdateRequest;
import com.companycrm.dto.CallingListDto;
import com.companycrm.dto.HrUpdateDto;
import com.companycrm.entity.Company;
import com.companycrm.entity.HrContact;
import com.companycrm.entity.HrUpdate;
import com.companycrm.entity.User;
import com.companycrm.exception.ResourceNotFoundException;
import com.companycrm.repository.HrContactRepository;
import com.companycrm.repository.HrUpdateRepository;
import com.companycrm.repository.ReminderRepository;
import com.companycrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CallingListService {

    private static final Logger logger = LoggerFactory.getLogger(CallingListService.class);

    private final HrUpdateRepository hrUpdateRepository;
    private final HrContactRepository hrContactRepository;
    private final UserRepository userRepository;
    private final ReminderRepository reminderRepository;

    @Transactional(readOnly = true)
    public List<CallingListDto> getTodaysCallingList(String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        long startOfDay = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli();
        long endOfDay = LocalDate.now().atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC).toEpochMilli();

        List<HrUpdate> todaysUpdates = hrUpdateRepository.findTodaysUpdatesByUser(currentUser.getId(), startOfDay, endOfDay);

        return todaysUpdates.stream()
                .map(this::mapHrUpdateToCallingListDto)
                .collect(Collectors.toList());
    }

    public HrUpdateDto addCallUpdate(Long hrContactId, AddCallUpdateRequest request, String currentUserEmail) {
        logger.info("Attempting to add call update for hrContactId: {}", hrContactId);

        HrContact hrContact = hrContactRepository.findById(hrContactId)
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + hrContactId));
        logger.info("Found HrContact: {}", hrContact);

        Company company = hrContact.getCompany();
        if (company == null) {
            logger.error("Data integrity issue: HR Contact with id {} is not associated with a company.", hrContactId);
            throw new IllegalStateException("Data integrity issue: HR Contact with id " + hrContactId + " is not associated with a company.");
        }
        logger.info("Found Company: {}", company);

        User createdBy = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));
        logger.info("Found User: {}", createdBy);

        String formattedUpdate = String.format("[%s] %s", request.getTime().toString(), request.getUpdate());
        long timestamp = LocalDateTime.now().with(request.getTime()).toInstant(ZoneOffset.UTC).toEpochMilli();

        HrUpdate hrUpdate = HrUpdate.builder()
                .updateText(formattedUpdate)
                .company(company)
                .hrContact(hrContact)
                .createdBy(createdBy)
                .timestamp(timestamp)
                .build();
        logger.info("Constructed HrUpdate entity: {}", hrUpdate);

        try {
            HrUpdate savedHrUpdate = hrUpdateRepository.save(hrUpdate);
            logger.info("Successfully saved HrUpdate with id: {}", savedHrUpdate.getId());
            return mapToDto(savedHrUpdate);
        } catch (Exception e) {
            logger.error("Error saving HrUpdate entity: {}", e.getMessage(), e);
            throw e; // Re-throw the exception to trigger the 500 error response
        }
    }

    public void deleteReminder(Long reminderId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        hrUpdateRepository.findById(reminderId).ifPresent(hrUpdate -> {
            if (!Objects.equals(hrUpdate.getCreatedBy().getId(), currentUser.getId())) {
                throw new AccessDeniedException("You are not authorized to delete this update.");
            }
            hrUpdateRepository.delete(hrUpdate);
        });
    }

    private CallingListDto mapHrUpdateToCallingListDto(HrUpdate hrUpdate) {
        Company company = hrUpdate.getCompany();
        HrContact hrContact = hrUpdate.getHrContact();

        // Extract time from the formatted updateText, e.g., "[14:30:00] some text"
        LocalTime reminderTime = null;
        String reminderNote = hrUpdate.getUpdateText();
        if (reminderNote != null && reminderNote.startsWith("[")) {
            try {
                int closingBracketIndex = reminderNote.indexOf(']');
                if (closingBracketIndex > 0) {
                    reminderTime = LocalTime.parse(reminderNote.substring(1, closingBracketIndex));
                    reminderNote = reminderNote.substring(closingBracketIndex + 1).trim();
                }
            } catch (Exception e) {
                logger.warn("Could not parse time from update text: {}", hrUpdate.getUpdateText());
                // reminderTime will remain null, and reminderNote will be the full text
            }
        }

        return CallingListDto.builder()
                .companyName(company != null ? company.getName() : null)
                .hrName(hrContact != null ? hrContact.getHrName() : null)
                .mobile(hrContact != null ? hrContact.getMobile() : null)
                .reminderTime(reminderTime)
                .reminderNote(reminderNote)
                .build();
    }

    private HrUpdateDto mapToDto(HrUpdate hrUpdate) {
        Company company = hrUpdate.getCompany();
        HrContact hrContact = hrUpdate.getHrContact();
        User createdBy = hrUpdate.getCreatedBy();

        return HrUpdateDto.builder()
                .id(hrUpdate.getId())
                .updateText(hrUpdate.getUpdateText())
                .companyId(company != null ? company.getId() : null)
                .companyName(company != null ? company.getName() : null)
                .hrContactId(hrContact != null ? hrContact.getId() : null)
                .hrName(hrContact != null ? hrContact.getHrName() : null)
                .createdByUserId(createdBy != null ? createdBy.getId() : null)
                .createdByName(createdBy != null ? createdBy.getFirstName() + " " + createdBy.getLastName() : null)
                .timestamp(hrUpdate.getTimestamp())
                .build();
    }
}