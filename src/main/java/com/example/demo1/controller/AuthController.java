
package com.example.demo1.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo1.dto.AuthResponse;
import com.example.demo1.dto.RegisterRequest;
import com.example.demo1.dto.SigninRequest;
import com.example.demo1.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Register API
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Signin API
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signin(
            @Valid @RequestBody SigninRequest request) {

        AuthResponse response = authService.signin(request);

        return ResponseEntity.ok(response);
    }

    // Protected Profile API
    @GetMapping("/profile")
    public ResponseEntity<Map<String, String>> profile(
            Authentication authentication) {

        return ResponseEntity.ok(
                Map.of(
                        "message", "Profile accessed successfully",
                        "username", authentication.getName()
                )
        );
    }
}
