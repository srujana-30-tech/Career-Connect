package com.careerconnect.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Configures Cross-Origin Resource Sharing (CORS) so the local frontend
 * (e.g., Live Server on port 5500 or npx serve on port 3000) can call the
 * Spring Boot REST API running on port 8080.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${cors.allowed-origins:http://localhost:5500,http://127.0.0.1:5500,http://localhost:3000,http://127.0.0.1:3000}")
    private String allowedOriginsRaw;

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        String raw = allowedOriginsRaw != null ? allowedOriginsRaw : "";
        List<String> originList = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (part != null) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    originList.add(trimmed);
                }
            }
        }
        String[] origins = originList.toArray(new String[0]);

        registry.addMapping("/api/**")
                .allowedOrigins(Objects.requireNonNull(origins))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type", "Accept")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
