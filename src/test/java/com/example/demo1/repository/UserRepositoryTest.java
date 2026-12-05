
package com.example.demo1.repository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.example.demo1.entity.User;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveUserSuccessfully() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("arun", savedUser.getUsername());
        assertEquals("arun@gmail.com", savedUser.getEmail());
    }

    @Test
    void findUserByUsername() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        userRepository.save(user);

        Optional<User> result =
                userRepository.findByUsername("arun");

        assertTrue(result.isPresent());
        assertEquals("arun", result.get().getUsername());
    }

    @Test
    void findUserByEmail() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        userRepository.save(user);

        Optional<User> result =
                userRepository.findByEmail("arun@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("arun@gmail.com", result.get().getEmail());
    }

    @Test
    void checkUsernameExists() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        userRepository.save(user);

        assertTrue(userRepository.existsByUsername("arun"));
        assertFalse(userRepository.existsByUsername("unknown"));
    }

    @Test
    void checkEmailExists() {

        User user = new User(
                "arun",
                "arun@gmail.com",
                "encodedPassword"
        );

        userRepository.save(user);

        assertTrue(userRepository.existsByEmail("arun@gmail.com"));
        assertFalse(userRepository.existsByEmail("unknown@gmail.com"));
    }
}
