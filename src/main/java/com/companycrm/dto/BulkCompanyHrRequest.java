package com.companycrm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BulkCompanyHrRequest {
    
    @NotBlank(message = "Company name is required")
    private String companyName;
    
    @NotBlank(message = "HR name is required")
    private String hrName;
    
    @NotBlank(message = "HR Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Contact number is required")
    private String contactNumber;
    
    private String linkedinUrl;
}