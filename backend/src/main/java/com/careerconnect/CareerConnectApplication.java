package com.careerconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Career Connect Spring Boot backend application.
 *
 * Career Connect is a student career portal mini project built for
 * Advanced Java FA2 using Spring Boot, Firebase Auth, and Cloud Firestore.
 */
@SpringBootApplication
public class CareerConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerConnectApplication.class, args);
    }
}
