package com.careerconnect.controller;

import com.careerconnect.config.DemoAuthService;
import com.careerconnect.model.UserProfile;
import com.careerconnect.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Authentication endpoints active ONLY when careerconnect.mode=demo is explicitly set.
 * In default Firebase mode, these endpoints do not exist and authentication is handled
 * exclusively through Firebase Auth + Firebase ID token verification.
 */
@RestController
@RequestMapping("/api/auth")
@ConditionalOnProperty(name = "careerconnect.mode", havingValue = "demo")
public class DemoAuthController {

    private final DemoAuthService demoAuthService;
    private final UserService userService;

    public DemoAuthController(DemoAuthService demoAuthService, UserService userService) {
        this.demoAuthService = demoAuthService;
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody Map<String, String> payload) {
        Map<String, Object> result = demoAuthService.signup(
                payload.get("name"),
                payload.get("email"),
                payload.get("password"));
        Object user = result.get("user");
        if (user instanceof UserProfile profile) {
            userService.upsertUser(profile);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> payload) {
        Map<String, Object> result = demoAuthService.login(
                payload.get("email"),
                payload.get("password"));
        Object user = result.get("user");
        if (user instanceof UserProfile profile) {
            userService.upsertUser(profile);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            demoAuthService.logout(header.substring("Bearer ".length()).trim());
        }
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfile> me(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer "))
                ? header.substring("Bearer ".length()).trim()
                : "";
        return ResponseEntity.ok(demoAuthService.verifyToken(token));
    }
}
