/**
 * Career Connect - Frontend Firebase Configuration
 */

export const firebaseConfig = {
  apiKey: "AIzaSyBaLXuqNHZVzxOEJzLbSnmAMaQRuByFg40",
  authDomain: "career-connect-a8598.firebaseapp.com",
  projectId: "career-connect-a8598",
  storageBucket: "career-connect-a8598.firebasestorage.app",
  messagingSenderId: "1076810037729",
  appId: "1:1076810037729:web:89bff17dc457e236823aa0",
  measurementId: "G-BKPX1R68FP"
};

export const API_BASE_URL = "http://localhost:8080";

export function isFirebaseConfigured() {
  return (
    Boolean(firebaseConfig.apiKey) &&
    !firebaseConfig.apiKey.startsWith("YOUR_") &&
    Boolean(firebaseConfig.projectId) &&
    !firebaseConfig.projectId.startsWith("YOUR_")
  );
}