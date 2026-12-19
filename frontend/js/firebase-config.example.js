// Import the functions you need from the SDKs you need
import { initializeApp } from "firebase/app";
import { getAnalytics } from "firebase/analytics";
// TODO: Add SDKs for Firebase products that you want to use
// https://firebase.google.com/docs/web/setup#available-libraries

// Your web app's Firebase configuration
// For Firebase JS SDK v7.20.0 and later, measurementId is optional
const firebaseConfig = {
  apiKey: "AIzaSyBaLXuqNHZVzxOEJzLbSnmAMaQRuByFg40",
  authDomain: "career-connect-a8598.firebaseapp.com",
  projectId: "career-connect-a8598",
  storageBucket: "career-connect-a8598.firebasestorage.app",
  messagingSenderId: "1076810037729",
  appId: "1:1076810037729:web:89bff17dc457e236823aa0",
  measurementId: "G-BKPX1R68FP"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const analytics = getAnalytics(app);