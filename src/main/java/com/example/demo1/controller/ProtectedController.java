
package com.example.demo1.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class ProtectedController {

    @GetMapping("/dashboard")
    public Map<String, String> dashboard(Authentication authentication) {

        Map<String, String> response = new HashMap<>();

        response.put("message", "Welcome to the protected dashboard!");
        response.put("username", authentication.getName());
        response.put("status", "Authenticated successfully");

        return response;
    }
}
