package com.companycrm.config;

import com.companycrm.entity.User;
import com.companycrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class AdminUserSeeder implements ApplicationRunner {

    private final AdminProperties adminProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!adminProperties.isEnabled()) {
            return;
        }

        validateAdminProperties();

        userRepository.findByEmail(adminProperties.getEmail())
                .ifPresentOrElse(this::ensureAdminRole, this::createAdminUser);
    }

    private void validateAdminProperties() {
        if (!StringUtils.hasText(adminProperties.getEmail())) {
            throw new IllegalStateException("app.admin.email is required when app.admin.enabled=true");
        }
        if (!StringUtils.hasText(adminProperties.getPassword())) {
            throw new IllegalStateException("app.admin.password is required when app.admin.enabled=true");
        }
        if (!StringUtils.hasText(adminProperties.getFirstName())) {
            throw new IllegalStateException("app.admin.first-name is required when app.admin.enabled=true");
        }
        if (!StringUtils.hasText(adminProperties.getLastName())) {
            throw new IllegalStateException("app.admin.last-name is required when app.admin.enabled=true");
        }
    }

    private void ensureAdminRole(User user) {
        boolean changed = false;

        if (user.getRole() != User.UserRole.ADMIN) {
            user.setRole(User.UserRole.ADMIN);
            changed = true;
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            user.setEnabled(true);
            changed = true;
        }

        if (changed) {
            userRepository.save(user);
        }
    }

    private void createAdminUser() {
        User admin = User.builder()
                .email(adminProperties.getEmail())
                .password(passwordEncoder.encode(adminProperties.getPassword()))
                .firstName(adminProperties.getFirstName())
                .lastName(adminProperties.getLastName())
                .phoneNumber(adminProperties.getPhone())
                .role(User.UserRole.ADMIN)
                .enabled(true)
                .build();

        userRepository.save(admin);
    }
}
