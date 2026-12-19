import { API_BASE_URL } from "./firebase-config.js";

/**
 * Fetches backend health & active runtime mode ("firebase" or "demo").
 */
export async function fetchBackendHealth() {
  const response = await fetch(`${API_BASE_URL}/api/health`, {
    method: "GET",
    headers: { Accept: "application/json" }
  });
  if (!response.ok) {
    throw new Error("Backend health check failed.");
  }
  return response.json();
}

/**
 * Sends an authenticated HTTP request to the Spring Boot backend
 * attaching the ID/session token in the Authorization: Bearer header.
 */
export async function apiRequest(path, options = {}, token = null) {
  const headers = {
    Accept: "application/json",
    ...(options.headers || {})
  };

  if (options.body && !headers["Content-Type"]) {
    headers["Content-Type"] = "application/json";
  }

  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers
    });
  } catch (networkErr) {
    throw new Error(
      "Cannot reach the Career Connect backend at " +
        API_BASE_URL +
        ". Make sure Spring Boot is running."
    );
  }

  let data = null;
  const contentType = response.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    data = await response.json();
  }

  if (!response.ok) {
    const message =
      (data && data.message) ||
      `Request failed with status ${response.status}.`;
    const error = new Error(message);
    error.status = response.status;
    error.data = data;
    throw error;
  }

  return data;
}
