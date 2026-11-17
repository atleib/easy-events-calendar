package com.easyevents.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * app.jwt.secret must be at least 32 characters (256 bits) for HS256.
 * In production set it with the JWT_SECRET environment variable.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration ttl) {
    public JwtProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) must be at least 32 characters");
        }
        if (ttl == null) {
            ttl = Duration.ofDays(7);
        }
    }
}
