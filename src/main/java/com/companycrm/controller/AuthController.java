package com.companycrm.controller;

import com.companycrm.dto.AuthRequest;
import com.companycrm.dto.AuthResponse;
import com.companycrm.dto.UserDto;
import com.companycrm.service.AuthService;
import com.companycrm.util.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.login(authRequest);
        return ResponseEntity.success("Login successful", response);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserDto userDto,
                                                  @RequestParam String password) {
        AuthResponse response = authService.register(userDto, password);
        return ResponseEntity.created("User registered successfully", response);
    }
}

