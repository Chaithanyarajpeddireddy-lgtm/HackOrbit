package com.hackorbit.common.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Jwt jwt,
        Scheduler scheduler,
        Cors cors,
        Ai ai
) {
    public record Jwt(String secret, long accessExpirationMs, long refreshExpirationMs) {}

    public record Scheduler(String token) {}

    public record Cors(List<String> allowedOrigins) {}

    public record Ai(String provider, String searchProvider) {}
}
