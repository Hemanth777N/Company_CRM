package com.companycrm.controller;

import com.companycrm.dto.CreateHrContactRequest;
import com.companycrm.dto.HrContactDto;
import com.companycrm.service.HrContactService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HrContactController {

    private final HrContactService hrContactService;

    // Create HR Contact under a specific company
    @PostMapping("/companies/{companyId}/hr-contacts")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HrContactDto> createHrContact(@PathVariable Long companyId, 
                                                        @Valid @RequestBody CreateHrContactRequest request) {
        HrContactDto createdHrContact = hrContactService.createHrContact(companyId, request);
        return ResponseEntity.created("HR Contact created successfully", createdHrContact);
    }

    @GetMapping("/hr-contacts/{id}")
    public ResponseEntity<HrContactDto> getHrContactById(@PathVariable Long id) {
        HrContactDto hrContact = hrContactService.getHrContactById(id);
        return ResponseEntity.success(hrContact);
    }

    @GetMapping("/hr-contacts")
    public ResponseEntity<List<HrContactDto>> getAllHrContacts() {
        List<HrContactDto> hrContacts = hrContactService.getAllHrContacts();
        return ResponseEntity.success(hrContacts);
    }
    
    @GetMapping("/companies/{companyId}/hr-contacts")
    public ResponseEntity<List<HrContactDto>> getHrContactsByCompanyId(@PathVariable Long companyId) {
        List<HrContactDto> hrContacts = hrContactService.getHrContactsByCompanyId(companyId);
        return ResponseEntity.success(hrContacts);
    }

    @PutMapping("/hr-contacts/{id}")
    public ResponseEntity<HrContactDto> updateHrContact(@PathVariable Long id,
                                                        @Valid @RequestBody CreateHrContactRequest request) {
        HrContactDto updatedHrContact = hrContactService.updateHrContact(id, request);
        return ResponseEntity.success("HR Contact updated successfully", updatedHrContact);
    }

    @DeleteMapping("/hr-contacts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHrContact(@PathVariable Long id) {
        hrContactService.deleteHrContact(id);
    }
}