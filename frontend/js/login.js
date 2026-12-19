import {
  detectMode,
  getCurrentSession,
  loginWithEmail,
  loginWithGoogle,
  signupWithEmail
} from "./auth.js";
import { showToast } from "./ui.js";

const tabLogin = document.getElementById("tabLogin");
const tabSignup = document.getElementById("tabSignup");
const nameGroup = document.getElementById("nameGroup");
const fullNameInput = document.getElementById("fullName");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const authForm = document.getElementById("authForm");
const submitBtn = document.getElementById("submitBtn");
const googleSignInBtn = document.getElementById("googleSignInBtn");
const authError = document.getElementById("authError");
const modeBanner = document.getElementById("modeBanner");

let isSignupMode = false;

init();

async function init() {
  // Redirect straight to the portal if already authenticated
  try {
    const session = await getCurrentSession();
    if (session) {
      window.location.replace("./index.html");
      return;
    }
  } catch {
    // Allow staying on login page if session check fails
  }

  const mode = await detectMode();
  if (mode === "demo") {
    modeBanner.classList.remove("hidden");
    modeBanner.innerHTML =
      "<strong>Local Demo Mode Active</strong> — Backend is running with <code>careerconnect.mode=demo</code>. Try <strong>aarav@student.edu</strong> / <strong>demo1234</strong> or sign up with a new account.";
  }

  tabLogin.addEventListener("click", () => setMode(false));
  tabSignup.addEventListener("click", () => setMode(true));
  authForm.addEventListener("submit", handleFormSubmit);
  googleSignInBtn.addEventListener("click", handleGoogleSignIn);
}

function setMode(signup) {
  isSignupMode = signup;
  clearError();

  tabLogin.classList.toggle("active", !signup);
  tabLogin.setAttribute("aria-selected", String(!signup));
  tabSignup.classList.toggle("active", signup);
  tabSignup.setAttribute("aria-selected", String(signup));

  nameGroup.classList.toggle("hidden", !signup);
  passwordInput.setAttribute("autocomplete", signup ? "new-password" : "current-password");
  submitBtn.textContent = signup ? "Create Account" : "Log In";
}

function showError(message) {
  authError.textContent = message;
  authError.classList.remove("hidden");
}

function clearError() {
  authError.textContent = "";
  authError.classList.add("hidden");
}

function setLoading(loading) {
  submitBtn.disabled = loading;
  googleSignInBtn.disabled = loading;
  if (loading) {
    submitBtn.innerHTML = `<span class="spinner" aria-hidden="true"></span><span>${isSignupMode ? "Creating account..." : "Signing in..."}</span>`;
  } else {
    submitBtn.textContent = isSignupMode ? "Create Account" : "Log In";
  }
}

async function handleFormSubmit(event) {
  event.preventDefault();
  clearError();

  const name = fullNameInput.value.trim();
  const email = emailInput.value.trim();
  const password = passwordInput.value;

  // Client-side validation for quick, clear feedback
  if (isSignupMode && name.length < 2) {
    showError("Please enter your full name (at least 2 characters).");
    fullNameInput.focus();
    return;
  }

  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailPattern.test(email)) {
    showError("Please enter a valid email address.");
    emailInput.focus();
    return;
  }

  if (password.length < 6) {
    showError("Password must be at least 6 characters long.");
    passwordInput.focus();
    return;
  }

  setLoading(true);
  try {
    if (isSignupMode) {
      await signupWithEmail(name, email, password);
      showToast("Account created! Redirecting to Career Connect...");
    } else {
      await loginWithEmail(email, password);
      showToast("Welcome back! Redirecting...");
    }
    window.location.replace("./index.html");
  } catch (err) {
    showError(formatAuthError(err));
  } finally {
    setLoading(false);
  }
}

async function handleGoogleSignIn() {
  clearError();
  googleSignInBtn.disabled = true;
  try {
    await loginWithGoogle();
    showToast("Signed in with Google!");
    window.location.replace("./index.html");
  } catch (err) {
    showError(formatAuthError(err));
  } finally {
    googleSignInBtn.disabled = false;
  }
}

function formatAuthError(err) {
  const code = err && err.code ? err.code : "";
  switch (code) {
    case "auth/email-already-in-use":
      return "An account with this email already exists. Please log in instead.";
    case "auth/invalid-credential":
    case "auth/wrong-password":
    case "auth/user-not-found":
      return "Incorrect email or password. Please check your credentials.";
    case "auth/weak-password":
      return "Password is too weak. Use at least 6 characters.";
    case "auth/popup-closed-by-user":
      return "Google sign-in popup was closed before completing.";
    default:
      return err && err.message ? err.message : "Authentication failed. Please try again.";
  }
}
