package com.foodordering.identity.application;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.identity")
public record AccountTokenProperties(
        Duration refreshTokenExpiration,
        Duration passwordResetTokenExpiration
) {
}
