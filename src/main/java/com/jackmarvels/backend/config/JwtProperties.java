package com.jackmarvels.backend.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret;
    private long accessTokenExpiry = 3600;    // seconds — default 1 hour
    private long refreshTokenExpiry = 86400;    // seconds — default 24 hours

    @PostConstruct
    public void valid(){
        // Fail fast on startup if secret is missing
        if(secret == null || secret.isBlank()){
            throw new IllegalStateException(
                    "JWT secret is not configured. " +
                            "Set JWT_SECRET environment variable.");
        }
        if (secret.length() < 32) {
            throw new IllegalStateException(
                    "JWT secret must be at least 32 characters for security.");
        }
    }

}
