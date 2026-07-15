package com.companycrm.service;

import com.companycrm.dto.DashboardDto;
import com.companycrm.dto.HrUpdateDto;
import com.companycrm.dto.ReminderDto;
import com.companycrm.repository.CompanyRepository;
import com.companycrm.repository.HrContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final CompanyRepository companyRepository;
    private final HrContactRepository hrContactRepository;
    private final ReminderService reminderService;
    private final HrUpdateService hrUpdateService;

    public DashboardDto getDashboardData() {
        long totalCompanies = companyRepository.count();
        long totalHrs = hrContactRepository.count();
        
        List<ReminderDto> todaysReminders = reminderService.getRemindersForToday();
        
        // Let's assume we want top 10 latest updates
        List<HrUpdateDto> latestUpdates = hrUpdateService.getLatestUpdates(10);

        return DashboardDto.builder()
                .totalCompanies(totalCompanies)
                .totalHrs(totalHrs)
                .todaysReminders(todaysReminders)
                .latestUpdates(latestUpdates)
                .build();
    }
}