package com.companycrm.controller;

import com.companycrm.dto.CreateReminderRequest;
import com.companycrm.dto.ReminderDto;
import com.companycrm.service.ReminderService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping("/hr-contacts/{hrContactId}/reminders")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ReminderDto> createReminder(@PathVariable Long hrContactId,
                                                      @Valid @RequestBody CreateReminderRequest request,
                                                      Authentication authentication) {
        String currentUserEmail = authentication.getName();
        ReminderDto createdReminder = reminderService.createReminder(hrContactId, request, currentUserEmail);
        return ResponseEntity.created("Reminder created successfully", createdReminder);
    }

    @GetMapping("/reminders")
    public ResponseEntity<List<ReminderDto>> getAllReminders() {
        List<ReminderDto> reminders = reminderService.getAllReminders();
        return ResponseEntity.success(reminders);
    }

    @GetMapping("/reminders/today")
    public ResponseEntity<List<ReminderDto>> getRemindersForToday() {
        List<ReminderDto> reminders = reminderService.getRemindersForToday();
        return ResponseEntity.success(reminders);
    }

    @PutMapping("/reminders/{id}")
    public ResponseEntity<ReminderDto> updateReminder(@PathVariable Long id, @Valid @RequestBody CreateReminderRequest request) {
        ReminderDto updatedReminder = reminderService.updateReminder(id, request);
        return ResponseEntity.success("Reminder updated successfully", updatedReminder);
    }

}