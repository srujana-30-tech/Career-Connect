package com.careerconnect.config;

import com.careerconnect.exception.InvalidRequestException;
import com.careerconnect.exception.UnauthorizedException;
import com.careerconnect.model.UserProfile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Local authentication helper used ONLY when careerconnect.mode=demo is explicitly set.
 * Never active in default Firebase mode.
 */
@Service
@ConditionalOnProperty(name = "careerconnect.mode", havingValue = "demo")
public class DemoAuthService {

    private record DemoAccount(UserProfile profile, String passwordHash) {
    }

    // ADVANCED JAVA CONCEPT: Collection Framework (HashMap)
    private final Map<String, DemoAccount> accountsByEmail = new HashMap<>();
    private final Map<String, UserProfile> activeTokens = new HashMap<>();

    public DemoAuthService() {
        // Pre-create one demo student account for quick testing
        registerInternal("Aarav Sharma", "aarav@student.edu", "demo1234");
    }

    public synchronized Map<String, Object> signup(String name, String email, String password) {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidRequestException("Full name must be at least 2 characters.");
        }
        if (email == null || !email.trim().contains("@")) {
            throw new InvalidRequestException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new InvalidRequestException("Password must be at least 6 characters.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (accountsByEmail.containsKey(normalizedEmail)) {
            throw new InvalidRequestException("An account with this email already exists.");
        }

        UserProfile profile = registerInternal(name.trim(), normalizedEmail, password);
        String token = issueToken(profile);
        return buildAuthPayload(token, profile);
    }

    public synchronized Map<String, Object> login(String email, String password) {
        if (email == null || password == null) {
            throw new UnauthorizedException("Email and password are required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        DemoAccount account = accountsByEmail.get(normalizedEmail);
        if (account == null || !account.passwordHash().equals(hashPassword(password))) {
            throw new UnauthorizedException("Invalid email or password.");
        }
        String token = issueToken(account.profile());
        return buildAuthPayload(token, account.profile());
    }

    public synchronized UserProfile verifyToken(String token) {
        UserProfile profile = activeTokens.get(token);
        if (profile == null) {
            throw new UnauthorizedException("Invalid or expired demo session token.");
        }
        return profile;
    }

    public synchronized void logout(String token) {
        if (token != null) {
            activeTokens.remove(token);
        }
    }

    private UserProfile registerInternal(String name, String normalizedEmail, String password) {
        String uid = "demo-" + UUID.randomUUID().toString().substring(0, 8);
        UserProfile profile = new UserProfile(uid, name, normalizedEmail);
        accountsByEmail.put(normalizedEmail, new DemoAccount(profile, hashPassword(password)));
        return profile;
    }

    private String issueToken(UserProfile profile) {
        String token = "demo_" + UUID.randomUUID().toString().replace("-", "");
        activeTokens.put(token, profile);
        return token;
    }

    private Map<String, Object> buildAuthPayload(String token, UserProfile profile) {
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", profile);
        response.put("mode", "demo");
        return response;
    }

    private String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
