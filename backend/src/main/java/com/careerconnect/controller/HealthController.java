package com.careerconnect.controller;

import com.careerconnect.config.FirebaseConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Public health and runtime mode endpoint used by the frontend
 * to verify backend connectivity and active mode ("firebase" or "demo").
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final FirebaseConfig firebaseConfig;

    public HealthController(FirebaseConfig firebaseConfig) {
        this.firebaseConfig = firebaseConfig;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new HashMap<>();
        body.put("status", "UP");
        body.put("app", "Career Connect");
        body.put("mode", firebaseConfig.isDemoMode() ? "demo" : "firebase");
        return ResponseEntity.ok(body);
    }
}
