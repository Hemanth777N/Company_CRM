package com.companycrm.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateReminderRequest {

    @NotNull(message = "Reminder date is required")
    @FutureOrPresent(message = "Reminder date must be in the present or future")
    private LocalDate reminderDate;

    @NotNull(message = "Reminder time is required")
    private LocalTime reminderTime;

    @NotBlank(message = "Reminder note is required")
    private String reminderNote;
}