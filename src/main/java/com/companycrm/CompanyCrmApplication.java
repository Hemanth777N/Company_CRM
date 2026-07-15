package com.companycrm;

import com.companycrm.config.AdminProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AdminProperties.class)
public class CompanyCrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanyCrmApplication.class, args);
    }
}
