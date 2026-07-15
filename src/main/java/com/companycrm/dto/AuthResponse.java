package com.companycrm.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;

    @Builder.Default
    private String type = "Bearer";

    private String email;

    private String firstName;

    private String lastName;

    private String role;
    
    private Long expiresIn;
}