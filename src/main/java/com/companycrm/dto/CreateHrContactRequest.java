package com.companycrm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateHrContactRequest {

    @NotBlank(message = "HR name is required")
    private String hrName;

    private String email;

    private String mobile;

    private String linkedin;
}