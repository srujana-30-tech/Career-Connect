package com.careerconnect.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Initializes the Firebase Admin SDK for server-side Firestore access
 * and Firebase ID token verification.
 *
 * Reads the path to serviceAccountKey.json from application.properties
 * (or uses GOOGLE_APPLICATION_CREDENTIALS if configured).
 *
 * When careerconnect.mode=demo is explicitly set, Firebase initialization
 * is skipped so the app can run offline for local viva demonstrations.
 */
@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    @Value("${careerconnect.mode:firebase}")
    private String appMode;

    @Value("${firebase.service-account-path:src/main/resources/serviceAccountKey.json}")
    private String serviceAccountPath;

    private boolean firebaseReady = false;

    @PostConstruct
    public void initialize() {
        if (isDemoMode()) {
            log.warn("Career Connect started in EXPLICIT DEMO MODE (careerconnect.mode=demo). "
                    + "Using in-memory Collections/Generics instead of Firebase Firestore.");
            return;
        }

        if (!FirebaseApp.getApps().isEmpty()) {
            firebaseReady = true;
            return;
        }

        try {
            GoogleCredentials credentials = loadCredentials();
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build();
            FirebaseApp.initializeApp(options);
            firebaseReady = true;
            log.info("Firebase Admin SDK initialized successfully.");
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Failed to initialize Firebase Admin SDK. Place your serviceAccountKey.json at '"
                            + serviceAccountPath
                            + "' (see README.md), or run explicitly in offline demo mode with "
                            + "--careerconnect.mode=demo",
                    ex);
        }
    }

    private GoogleCredentials loadCredentials() throws IOException {
        Path keyPath = Path.of(serviceAccountPath);
        if (Files.exists(keyPath)) {
            try (InputStream stream = new FileInputStream(keyPath.toFile())) {
                return GoogleCredentials.fromStream(stream);
            }
        }
        // Fallback to standard GOOGLE_APPLICATION_CREDENTIALS environment variable
        return GoogleCredentials.getApplicationDefault();
    }

    public boolean isDemoMode() {
        return "demo".equalsIgnoreCase(appMode != null ? appMode.trim() : "firebase");
    }

    public boolean isFirebaseReady() {
        return firebaseReady && !isDemoMode();
    }

    public Firestore getFirestore() {
        if (!isFirebaseReady()) {
            throw new IllegalStateException("Firestore is not initialized (currently in demo mode).");
        }
        return FirestoreClient.getFirestore();
    }
}
