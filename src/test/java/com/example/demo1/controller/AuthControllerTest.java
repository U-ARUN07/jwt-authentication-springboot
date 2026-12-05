
package com.example.demo1.controller;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.example.demo1.dto.AuthResponse;
import com.example.demo1.dto.RegisterRequest;
import com.example.demo1.dto.SigninRequest;
import com.example.demo1.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void registerUserSuccessfully() {

        RegisterRequest request = new RegisterRequest();

        AuthResponse response = new AuthResponse(
                "User registered successfully", null
        );

        when(authService.register(request)).thenReturn(response);

        ResponseEntity<AuthResponse> result =
                authController.register(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());

        verify(authService).register(request);
    }

    @Test
    void signinSuccessfully() {

        SigninRequest request = new SigninRequest();

        AuthResponse response = new AuthResponse(
                "Login successful", "sample-jwt-token"
        );

        when(authService.signin(request)).thenReturn(response);

        ResponseEntity<AuthResponse> result =
                authController.signin(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());

        verify(authService).signin(request);
    }

    @Test
    void getProfileSuccessfully() {

        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn("arun");

        ResponseEntity<Map<String, String>> result =
                authController.profile(authentication);

        assertEquals(HttpStatus.OK, result.getStatusCode());

        assertEquals(
                "Profile accessed successfully",
                result.getBody().get("message")
        );

        assertEquals(
                "arun",
                result.getBody().get("username")
        );
    }
}
