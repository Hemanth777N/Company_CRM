package com.companycrm.service;

import com.companycrm.dto.CreateReminderRequest;
import com.companycrm.dto.ReminderDto;
import com.companycrm.entity.HrContact;
import com.companycrm.entity.Reminder;
import com.companycrm.entity.User;
import com.companycrm.exception.ResourceNotFoundException;
import com.companycrm.repository.HrContactRepository;
import com.companycrm.repository.ReminderRepository;
import com.companycrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final HrContactRepository hrContactRepository;
    private final UserRepository userRepository;

    public ReminderDto createReminder(Long hrContactId, CreateReminderRequest request, String currentUserEmail) {
        HrContact hrContact = hrContactRepository.findById(hrContactId)
                .orElseThrow(() -> new ResourceNotFoundException("HrContact not found with id: " + hrContactId));

        User createdBy = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        Reminder reminder = Reminder.builder()
                .hrContact(hrContact)
                .reminderDate(request.getReminderDate())
                .reminderTime(request.getReminderTime())
                .reminderNote(request.getReminderNote())
                .createdBy(createdBy)
                .build();
                
        Reminder savedReminder = reminderRepository.save(reminder);
        return mapToDto(savedReminder);
    }

    @Transactional(readOnly = true)
    public List<ReminderDto> getAllReminders() {
        return reminderRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ReminderDto> getRemindersForToday() {
        return reminderRepository.findByReminderDate(LocalDate.now())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ReminderDto updateReminder(Long id, CreateReminderRequest request) {
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + id));

        reminder.setReminderDate(request.getReminderDate());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setReminderNote(request.getReminderNote());

        Reminder updatedReminder = reminderRepository.save(reminder);
        return mapToDto(updatedReminder);
    }

    private ReminderDto mapToDto(Reminder reminder) {
        return ReminderDto.builder()
                .id(reminder.getId())
                .hrName(reminder.getHrContact().getHrName())
                .reminderDate(reminder.getReminderDate())
                .reminderTime(reminder.getReminderTime())
                .reminderNote(reminder.getReminderNote())
                .build();
    }
}