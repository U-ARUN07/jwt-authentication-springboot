
package com.example.demo1.service;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.ExpiredJwtException;

class JwtServiceTest {

    private JwtService jwtService;

    private static final String SECRET =
            Base64.getEncoder().encodeToString(
                    "01234567890123456789012345678901"
                            .getBytes()
            );

    @BeforeEach
    void setUp() {
        // Token expiration: 60 seconds
        jwtService = new JwtService(SECRET, 60000);
    }

    @Test
    void generateTokenSuccessfully() {

        String token = jwtService.generateToken("arun");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUsernameSuccessfully() {

        String token = jwtService.generateToken("arun");

        String username = jwtService.extractUsername(token);

        assertEquals("arun", username);
    }

    @Test
    void validateTokenSuccessfully() {

        String token = jwtService.generateToken("arun");

        boolean result = jwtService.isTokenValid(token, "arun");

        assertTrue(result);
    }

    @Test
    void rejectTokenForDifferentUsername() {

        String token = jwtService.generateToken("arun");

        boolean result = jwtService.isTokenValid(token, "otherUser");

        assertFalse(result);
    }

    @Test
    void rejectExpiredToken() {

        JwtService expiredJwtService =
                new JwtService(SECRET, -1000);

        String token =
                expiredJwtService.generateToken("arun");

        assertThrows(
                ExpiredJwtException.class,
                () -> expiredJwtService.isTokenValid(token, "arun")
        );
    }
}
