package com.companycrm.controller;

import com.companycrm.dto.SearchResponseDto;
import com.companycrm.service.SearchService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<SearchResponseDto> search(@RequestParam(required = false, defaultValue = "") String keyword) {
        SearchResponseDto searchResponse = searchService.search(keyword);
        return ResponseEntity.success(searchResponse);
    }
}