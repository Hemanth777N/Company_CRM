package com.companycrm.controller;

import com.companycrm.dto.CreateHrUpdateRequest;
import com.companycrm.dto.HrUpdateDto;
import com.companycrm.service.HrUpdateService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HrUpdateController {

    private final HrUpdateService hrUpdateService;

    @PostMapping("/hr-updates")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HrUpdateDto> createHrUpdate(
            @Valid @RequestBody CreateHrUpdateRequest request,
            Authentication authentication) {

        // Guard against null authentication (expired/missing JWT token)
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Not authenticated - please login again");
        }

        String currentUserEmail = authentication.getName();
        HrUpdateDto createdHrUpdate = hrUpdateService.createHrUpdate(request, currentUserEmail);
        return ResponseEntity.created("HR Update added successfully", createdHrUpdate);
    }

    @GetMapping("/hr-updates")
    public ResponseEntity<List<HrUpdateDto>> getAllHrUpdates() {
        List<HrUpdateDto> hrUpdates = hrUpdateService.getAllHrUpdates();
        return ResponseEntity.success(hrUpdates);
    }

    @GetMapping("/hr-updates/company/{companyId}")
    public ResponseEntity<List<HrUpdateDto>> getHrUpdatesByCompany(@PathVariable Long companyId) {
        List<HrUpdateDto> hrUpdates = hrUpdateService.getHrUpdatesByCompany(companyId);
        return ResponseEntity.success(hrUpdates);
    }

    @GetMapping("/hr-updates/hr-contact/{hrContactId}")
    public ResponseEntity<List<HrUpdateDto>> getHrUpdatesByHrContact(@PathVariable Long hrContactId) {
        List<HrUpdateDto> hrUpdates = hrUpdateService.getHrUpdatesByHrContact(hrContactId);
        return ResponseEntity.success(hrUpdates);
    }
}