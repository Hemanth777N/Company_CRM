package com.companycrm.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderDto {

    private Long id;
    private String hrName;
    private LocalDate reminderDate;
    private LocalTime reminderTime;
    private String reminderNote;

}