
package com.example.demo1.service;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo1.dto.AuthResponse;
import com.example.demo1.dto.RegisterRequest;
import com.example.demo1.dto.SigninRequest;
import com.example.demo1.entity.User;
import com.example.demo1.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private SigninRequest signinRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("arun");
        registerRequest.setEmail("arun@gmail.com");
        registerRequest.setPassword("password123");

        signinRequest = new SigninRequest();
        signinRequest.setUsername("arun");
        signinRequest.setPassword("password123");
    }

    @Test
    void registerUserSuccessfully() {

        when(userRepository.existsByUsername("arun"))
                .thenReturn(false);

        when(userRepository.existsByEmail("arun@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        AuthResponse response = authService.register(registerRequest);

        assertEquals("User registered successfully",
                response.getMessage());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerWithDuplicateUsername() {

        when(userRepository.existsByUsername("arun"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(registerRequest)
        );

        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerWithDuplicateEmail() {

        when(userRepository.existsByUsername("arun"))
                .thenReturn(false);

        when(userRepository.existsByEmail("arun@gmail.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(registerRequest)
        );

        assertEquals(HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signinSuccessfully() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        when(userRepository.findByUsername("arun"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("arun"))
                .thenReturn("sample-jwt-token");

        AuthResponse response = authService.signin(signinRequest);

        assertEquals("Login successful", response.getMessage());
        assertEquals("sample-jwt-token", response.getToken());

        verify(jwtService).generateToken("arun");
    }

    @Test
    void signinWithIncorrectPassword() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        when(userRepository.findByUsername("arun"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword", "encodedPassword"))
                .thenReturn(false);

        signinRequest.setPassword("wrongPassword");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signin(signinRequest)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void signinWithUnknownUsername() {

        when(userRepository.findByUsername("arun"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signin(signinRequest)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());
    }
}
