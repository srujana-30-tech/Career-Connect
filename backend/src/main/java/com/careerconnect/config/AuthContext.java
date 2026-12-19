package com.careerconnect.config;

import com.careerconnect.model.UserProfile;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Helper utility to store and retrieve the authenticated user's profile
 * from the current HTTP request (set by FirebaseAuthFilter after token verification).
 */
public final class AuthContext {

    public static final String USER_ATTRIBUTE = "AUTHENTICATED_USER";

    private AuthContext() {
    }

    public static UserProfile getCurrentUser(HttpServletRequest request) {
        Object attr = request.getAttribute(USER_ATTRIBUTE);
        if (attr instanceof UserProfile profile) {
            return profile;
        }
        return null;
    }

    public static String getCurrentUserId(HttpServletRequest request) {
        UserProfile profile = getCurrentUser(request);
        return profile != null ? profile.getUid() : null;
    }
}
