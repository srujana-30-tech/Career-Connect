package com.careerconnect.config;

import com.careerconnect.model.ErrorResponse;
import com.careerconnect.model.UserProfile;
import com.careerconnect.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Security filter that intercepts every /api/** request and verifies the
 * Bearer token in the Authorization header.
 *
 * - In default Firebase mode: verifies the Firebase ID token using FirebaseAuth.verifyIdToken().
 * - In explicit demo mode: verifies the local session token via DemoAuthService.
 *
 * Public endpoints allowed without a token:
 *   - OPTIONS preflight requests
 *   - GET /api/health
 *   - /api/auth/** (exists only in explicit demo mode)
 */
@Component
public class FirebaseAuthFilter extends OncePerRequestFilter {

    private final FirebaseConfig firebaseConfig;
    private final UserService userService;
    private final ObjectMapper objectMapper;
    private final Optional<DemoAuthService> demoAuthService;

    public FirebaseAuthFilter(FirebaseConfig firebaseConfig,
                              UserService userService,
                              ObjectMapper objectMapper,
                              @Autowired(required = false) DemoAuthService demoAuthService) {
        this.firebaseConfig = firebaseConfig;
        this.userService = userService;
        this.objectMapper = objectMapper;
        this.demoAuthService = Optional.ofNullable(demoAuthService);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!path.startsWith("/api/")) {
            return true;
        }
        if (path.equals("/api/health")) {
            return true;
        }
        return firebaseConfig.isDemoMode() && path.startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeUnauthorized(response, "Missing or invalid Authorization header. Expected: Bearer <token>");
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            writeUnauthorized(response, "Authentication token is empty.");
            return;
        }

        try {
            UserProfile verifiedUser;
            if (firebaseConfig.isDemoMode()) {
                DemoAuthService service = demoAuthService.orElseThrow(
                        () -> new IllegalStateException("DemoAuthService is not available."));
                verifiedUser = service.verifyToken(token);
            } else {
                // Verify Firebase ID token with the Firebase Admin SDK
                FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);
                String uid = decodedToken.getUid();
                String email = decodedToken.getEmail() != null ? decodedToken.getEmail() : "";
                String name = decodedToken.getName() != null && !decodedToken.getName().isBlank()
                        ? decodedToken.getName()
                        : deriveNameFromEmail(email);

                verifiedUser = new UserProfile(uid, name, email);
                userService.upsertUser(verifiedUser);
            }

            request.setAttribute(AuthContext.USER_ATTRIBUTE, verifiedUser);
            filterChain.doFilter(request, response);
        } catch (FirebaseAuthException ex) {
            writeUnauthorized(response, "Invalid or expired Firebase ID token: " + ex.getMessage());
        } catch (RuntimeException ex) {
            writeUnauthorized(response, ex.getMessage());
        }
    }

    private String deriveNameFromEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "Student";
        }
        // ADVANCED JAVA CONCEPT: String Handling (substring)
        String localPart = email.substring(0, email.indexOf('@'));
        if (localPart.isEmpty()) {
            return "Student";
        }
        return localPart.substring(0, 1).toUpperCase() + localPart.substring(1);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                message);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
