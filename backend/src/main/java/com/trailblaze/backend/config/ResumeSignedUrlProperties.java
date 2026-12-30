package com.trailblaze.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.nio.charset.StandardCharsets;

@ConfigurationProperties(prefix = "app.resume.signed-url")
public record ResumeSignedUrlProperties(
        String publicBackendUrl,
        String signingSecret,
        long ttlSeconds) {

    public ResumeSignedUrlProperties {
        if (signingSecret != null) {
            signingSecret = signingSecret.trim();
        }
        if (publicBackendUrl == null || publicBackendUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "TRAILBLAZE_PUBLIC_BACKEND_URL must be configured");
        }

        URI publicUri;
        try {
            publicUri = URI.create(publicBackendUrl.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "TRAILBLAZE_PUBLIC_BACKEND_URL must be a valid absolute URL",
                    exception);
        }

        if ((!"http".equalsIgnoreCase(publicUri.getScheme())
                && !"https".equalsIgnoreCase(publicUri.getScheme()))
                || publicUri.getHost() == null
                || publicUri.getRawQuery() != null
                || publicUri.getRawFragment() != null
                || publicUri.getRawUserInfo() != null) {
            throw new IllegalArgumentException(
                    "TRAILBLAZE_PUBLIC_BACKEND_URL must be an HTTP(S) base URL without credentials, query, or fragment");
        }
        if ("http".equalsIgnoreCase(publicUri.getScheme())
                && !isLoopbackHost(publicUri.getHost())) {
            throw new IllegalArgumentException(
                    "TRAILBLAZE_PUBLIC_BACKEND_URL must use HTTPS except for loopback development URLs");
        }

        if (signingSecret == null || signingSecret.isBlank()) {
            throw new IllegalArgumentException(
                    "RESUME_SIGNING_SECRET must be configured");
        }
        if (signingSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException(
                    "RESUME_SIGNING_SECRET must contain at least 32 UTF-8 bytes");
        }
        if (ttlSeconds < 1 || ttlSeconds > 900) {
            throw new IllegalArgumentException(
                    "RESUME_SIGNED_URL_TTL_SECONDS must be between 1 and 900");
        }

        publicBackendUrl = publicUri.toString().replaceAll("/+$", "");
    }

    private static boolean isLoopbackHost(String host) {
        return "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host)
                || "[::1]".equals(host);
    }

    @Override
    public String toString() {
        return "ResumeSignedUrlProperties[publicBackendUrl=" + publicBackendUrl
                + ", signingSecret=[REDACTED], ttlSeconds=" + ttlSeconds + "]";
    }
}
