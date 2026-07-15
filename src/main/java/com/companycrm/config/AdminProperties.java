package com.companycrm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.admin")
public class AdminProperties {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
}
