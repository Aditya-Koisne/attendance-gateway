package com.example.gateway.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "sentry.api")
public class SentryApiProperties {

    /**
     * Sentry API base URL for attendance submissions
     */
    private String baseUrl = "https://sentrygateway.attendanceportal.com/api/attendance";

    /**
     * Sentry OAuth token endpoint
     */
    private String tokenUrl = "https://sentrygateway.attendanceportal.com/token";

    /**
     * Sentry API username for OAuth authentication
     */
    private String username;

    /**
     * Sentry API password for OAuth authentication
     */
    private String password;

    /**
     * Token cache duration in seconds (default: 23 hours)
     */
    private long tokenCacheDuration = 82800;

    /**
     * Connection timeout in milliseconds
     */
    private int connectionTimeout = 5000;

    /**
     * Read timeout in milliseconds
     */
    private int readTimeout = 10000;
}
