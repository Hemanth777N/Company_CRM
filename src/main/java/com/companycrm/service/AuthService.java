package com.companycrm.service;

import com.companycrm.dto.AuthRequest;
import com.companycrm.dto.AuthResponse;
import com.companycrm.dto.UserDto;
import com.companycrm.entity.User;
import com.companycrm.exception.ResourceNotFoundException;
import com.companycrm.repository.UserRepository;
import com.companycrm.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication service for login and registration
 * Handles JWT token generation and user authentication
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    /**
     * Authenticate user and generate JWT token
     *
     * @param authRequest login credentials
     * @return authentication response with JWT token
     * @throws ResourceNotFoundException if user not found
     * @throws BadCredentialsException if password is invalid or account is disabled
     */
    public AuthResponse login(AuthRequest authRequest) {
        logger.info("Attempting login for user: {}", authRequest.getEmail());

        User user = userRepository.findByEmail(authRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + authRequest.getEmail()));

        if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
            logger.warn("Invalid password attempt for user: {}", authRequest.getEmail());
            throw new BadCredentialsException("Invalid password");
        }

        if (!user.getEnabled()) {
            logger.warn("Login attempt for disabled user: {}", authRequest.getEmail());
            throw new BadCredentialsException("User account is disabled");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        logger.info("User {} logged in successfully", authRequest.getEmail());

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .expiresIn(jwtUtil.getJwtExpirationSeconds())
                .build();
    }

    /**
     * Register new user and generate JWT token
     *
     * @param userDto user information
     * @param password raw password
     * @return authentication response with JWT token
     */
    public AuthResponse register(UserDto userDto, String password) {
        logger.info("Attempting registration for user: {}", userDto.getEmail());

        // Use injected UserService to create user
        UserDto createdUser = userService.createUser(userDto, password);

        User user = userRepository.findByEmail(createdUser.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        logger.info("User {} registered successfully", userDto.getEmail());

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .expiresIn(jwtUtil.getJwtExpirationSeconds())
                .build();
    }

    /**
     * Validate JWT token
     *
     * @param token JWT token string
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    /**
     * Extract email from JWT token
     *
     * @param token JWT token string
     * @return email address
     */
    public String getEmailFromToken(String token) {
        return jwtUtil.getEmailFromToken(token);
    }

    /**
     * Refresh JWT token
     *
     * @param token current JWT token
     * @return new JWT token
     * @throws BadCredentialsException if token is invalid
     */
    public AuthResponse refreshToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new BadCredentialsException("Invalid or expired token");
        }

        String email = jwtUtil.getEmailFromToken(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String newToken = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(newToken)
                .type("Bearer")
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .expiresIn(jwtUtil.getJwtExpirationSeconds())
                .build();
    }
}