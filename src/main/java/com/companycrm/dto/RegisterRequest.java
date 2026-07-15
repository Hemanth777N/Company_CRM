package com.companycrm.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {

    @Valid
    private UserDto user;

    @NotBlank(message = "Password is required")
    private String password;
}