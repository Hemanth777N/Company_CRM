package com.companycrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateHrUpdateRequest {

    @NotBlank(message = "Update text is required")
    private String updateText;
}
