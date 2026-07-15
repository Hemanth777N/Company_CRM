package com.companycrm.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDto {

    private long totalCompanies;
    private long totalHrs;
    private List<ReminderDto> todaysReminders;
    private List<HrUpdateDto> latestUpdates;

}