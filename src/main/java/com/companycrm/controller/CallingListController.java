package com.companycrm.controller;

import com.companycrm.dto.AddCallUpdateRequest;
import com.companycrm.dto.CallingListDto;
import com.companycrm.dto.HrUpdateDto;
import com.companycrm.service.CallingListService;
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
public class CallingListController {

    private final CallingListService callingListService;

    @GetMapping("/calling-list/today")
    public ResponseEntity<List<CallingListDto>> getTodaysCallingList(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Not authenticated - please login again");
        }
        
        String currentUserEmail = authentication.getName();
        List<CallingListDto> callingList = callingListService.getTodaysCallingList(currentUserEmail);
        return ResponseEntity.success(callingList);
    }

    @PostMapping("/hr-contacts/{hrContactId}/updates")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HrUpdateDto> addCallUpdate(
            @PathVariable Long hrContactId,
            @Valid @RequestBody AddCallUpdateRequest request,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Not authenticated - please login again");
        }

        String currentUserEmail = authentication.getName();
        HrUpdateDto createdHrUpdate = callingListService.addCallUpdate(hrContactId, request, currentUserEmail);
        return ResponseEntity.created("Call update logged successfully", createdHrUpdate);
    }

    @DeleteMapping("/calling-list/{updateId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUpdateFromCallingList(
            @PathVariable Long updateId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Not authenticated - please login again");
        }

        String currentUserEmail = authentication.getName();
        callingListService.deleteReminder(updateId, currentUserEmail);
    }
}