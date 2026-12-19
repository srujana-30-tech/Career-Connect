package com.careerconnect.service;

import com.careerconnect.config.FirebaseConfig;
import com.careerconnect.model.UserProfile;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * Manages student user profiles in the Firestore "users" collection
 * (or in-memory map in explicit demo mode).
 */
@Service
public class UserService {

    private static final String USERS_COLLECTION = "users";

    private final FirebaseConfig firebaseConfig;

    // ADVANCED JAVA CONCEPT: Collection Framework (HashMap)
    private final HashMap<String, UserProfile> localUsers = new HashMap<>();

    public UserService(FirebaseConfig firebaseConfig) {
        this.firebaseConfig = firebaseConfig;
    }

    /**
     * Inserts or updates a user profile keyed by uid.
     */
    public void upsertUser(UserProfile user) {
        if (user == null || user.getUid() == null || user.getUid().isBlank()) {
            return;
        }
        localUsers.put(user.getUid(), user);

        if (firebaseConfig.isFirebaseReady()) {
            try {
                Firestore db = firebaseConfig.getFirestore();
                String uid = Objects.requireNonNull(user.getUid(), "User UID must not be null.");
                DocumentReference ref = db.collection(USERS_COLLECTION).document(uid);
                Map<String, Object> data = new HashMap<>();
                data.put("uid", user.getUid());
                data.put("name", user.getName());
                data.put("email", user.getEmail());
                ref.set(data).get();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException ex) {
                // Keep request flowing even if profile sync encounters a transient issue
            }
        }
    }

    public UserProfile findByUid(String uid) {
        return localUsers.get(uid);
    }
}
