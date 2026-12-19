import { API_BASE_URL, firebaseConfig, isFirebaseConfigured } from "./firebase-config.js";
import { fetchBackendHealth } from "./api.js";

const DEMO_TOKEN_KEY = "cc_demo_token";
const DEMO_USER_KEY = "cc_demo_user";

let activeMode = null; // "firebase" | "demo"
let firebaseAuth = null;
let firebaseSdk = null;

/**
 * Determines whether the backend is running in "firebase" or "demo" mode.
 */
export async function detectMode() {
  if (activeMode) return activeMode;
  try {
    const health = await fetchBackendHealth();
    activeMode = health.mode === "demo" ? "demo" : "firebase";
  } catch {
    // Default to Firebase mode if backend is unreachable so UI still communicates clearly
    activeMode = isFirebaseConfigured() ? "firebase" : "demo";
  }
  return activeMode;
}

/**
 * Lazily loads Firebase Auth ES modules from the official Google CDN
 * only when running in Firebase mode with valid configuration.
 */
async function ensureFirebaseAuth() {
  if (firebaseAuth && firebaseSdk) {
    return { auth: firebaseAuth, sdk: firebaseSdk };
  }
  if (!isFirebaseConfigured()) {
    throw new Error(
      "Firebase config is still using placeholder values. Paste your Firebase Web App config in frontend/js/firebase-config.js (or run the backend with --careerconnect.mode=demo)."
    );
  }

  const [{ initializeApp }, authMod] = await Promise.all([
    import("https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js"),
    import("https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js")
  ]);

  const app = initializeApp(firebaseConfig);
  firebaseAuth = authMod.getAuth(app);
  firebaseSdk = authMod;
  return { auth: firebaseAuth, sdk: firebaseSdk };
}

/**
 * Signs up a student using Email/Password.
 */
export async function signupWithEmail(name, email, password) {
  const mode = await detectMode();

  if (mode === "demo") {
    const res = await fetch(`${API_BASE_URL}/api/auth/signup`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ name, email, password })
    });
    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.message || "Could not create account.");
    }
    localStorage.setItem(DEMO_TOKEN_KEY, data.token);
    localStorage.setItem(DEMO_USER_KEY, JSON.stringify(data.user));
    return data.user;
  }

  const { auth, sdk } = await ensureFirebaseAuth();
  const credential = await sdk.createUserWithEmailAndPassword(auth, email, password);
  if (name) {
    await sdk.updateProfile(credential.user, { displayName: name });
  }
  return mapFirebaseUser(credential.user, name);
}

/**
 * Logs in a student using Email/Password.
 */
export async function loginWithEmail(email, password) {
  const mode = await detectMode();

  if (mode === "demo") {
    const res = await fetch(`${API_BASE_URL}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ email, password })
    });
    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.message || "Invalid email or password.");
    }
    localStorage.setItem(DEMO_TOKEN_KEY, data.token);
    localStorage.setItem(DEMO_USER_KEY, JSON.stringify(data.user));
    return data.user;
  }

  const { auth, sdk } = await ensureFirebaseAuth();
  const credential = await sdk.signInWithEmailAndPassword(auth, email, password);
  return mapFirebaseUser(credential.user);
}

/**
 * Signs in with Google via Firebase Authentication popup.
 */
export async function loginWithGoogle() {
  const mode = await detectMode();
  if (mode === "demo") {
    throw new Error(
      "Google Sign-In requires Firebase mode. Configure Firebase credentials in firebase-config.js and serviceAccountKey.json to enable it."
    );
  }
  const { auth, sdk } = await ensureFirebaseAuth();
  const provider = new sdk.GoogleAuthProvider();
  const credential = await sdk.signInWithPopup(auth, provider);
  return mapFirebaseUser(credential.user);
}

/**
 * Checks the current authenticated session and returns { user, token, mode }
 * or null if the user is not signed in.
 */
export async function getCurrentSession() {
  const mode = await detectMode();

  if (mode === "demo") {
    const token = localStorage.getItem(DEMO_TOKEN_KEY);
    if (!token) return null;

    try {
      const res = await fetch(`${API_BASE_URL}/api/auth/me`, {
        headers: { Authorization: `Bearer ${token}`, Accept: "application/json" }
      });
      if (!res.ok) {
        clearDemoSession();
        return null;
      }
      const user = await res.json();
      localStorage.setItem(DEMO_USER_KEY, JSON.stringify(user));
      return { user, token, mode };
    } catch {
      return null;
    }
  }

  if (!isFirebaseConfigured()) {
    return null;
  }

  const { auth, sdk } = await ensureFirebaseAuth();
  const firebaseUser = await new Promise((resolve) => {
    const unsubscribe = sdk.onAuthStateChanged(auth, (u) => {
      unsubscribe();
      resolve(u);
    });
  });

  if (!firebaseUser) return null;
  const token = await firebaseUser.getIdToken();
  return { user: mapFirebaseUser(firebaseUser), token, mode };
}

/**
 * Returns a fresh Bearer token for the active session.
 */
export async function getActiveToken() {
  const mode = await detectMode();
  if (mode === "demo") {
    return localStorage.getItem(DEMO_TOKEN_KEY);
  }
  if (!firebaseAuth || !firebaseAuth.currentUser) {
    return null;
  }
  return firebaseAuth.currentUser.getIdToken();
}

/**
 * Signs out the current user from Firebase or local demo session.
 */
export async function signOutUser() {
  const mode = await detectMode();
  if (mode === "demo") {
    const token = localStorage.getItem(DEMO_TOKEN_KEY);
    if (token) {
      try {
        await fetch(`${API_BASE_URL}/api/auth/logout`, {
          method: "POST",
          headers: { Authorization: `Bearer ${token}` }
        });
      } catch {
        // Ignore network errors while clearing local session
      }
    }
    clearDemoSession();
    return;
  }

  if (isFirebaseConfigured()) {
    const { auth, sdk } = await ensureFirebaseAuth();
    await sdk.signOut(auth);
  }
}

function clearDemoSession() {
  localStorage.removeItem(DEMO_TOKEN_KEY);
  localStorage.removeItem(DEMO_USER_KEY);
}

function mapFirebaseUser(user, fallbackName) {
  return {
    uid: user.uid,
    name: user.displayName || fallbackName || deriveNameFromEmail(user.email),
    email: user.email || ""
  };
}

function deriveNameFromEmail(email) {
  if (!email || !email.includes("@")) return "Student";
  const prefix = email.split("@")[0];
  return prefix.charAt(0).toUpperCase() + prefix.slice(1);
}
