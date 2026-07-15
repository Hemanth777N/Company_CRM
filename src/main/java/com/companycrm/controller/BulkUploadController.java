package com.companycrm.controller;

import com.companycrm.dto.BulkCompanyHrRequest;
import com.companycrm.service.BulkUploadService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/bulk")
@RequiredArgsConstructor
public class BulkUploadController {

    private final BulkUploadService bulkUploadService;

    @PostMapping("/company-hr")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<String> bulkCreateCompanyAndHr(@Valid @RequestBody List<BulkCompanyHrRequest> requests) {
        bulkUploadService.bulkCreateCompanyAndHr(requests);
        return ResponseEntity.created("Bulk upload processed successfully", "Processed " + requests.size() + " entries.");
    }
}