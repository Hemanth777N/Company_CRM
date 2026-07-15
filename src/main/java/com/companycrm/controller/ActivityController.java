package com.companycrm.controller;

import com.companycrm.dto.HrUpdateDto;
import com.companycrm.service.HrUpdateService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final HrUpdateService hrUpdateService;

    @GetMapping
    public ResponseEntity<List<HrUpdateDto>> getTeamActivityFeed() {
        // The getAllHrUpdates method already returns updates sorted by latest first
        // and contains Company Name, HR Name, Update Text, Added By, and Timestamp
        List<HrUpdateDto> activityFeed = hrUpdateService.getAllHrUpdates();
        return ResponseEntity.success(activityFeed);
    }
}