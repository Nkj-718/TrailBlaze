package com.trailblaze.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.util.regex.Pattern;

@ConfigurationProperties(prefix = "app.activepieces.resume-parser")
public record ActivepiecesResumeParserProperties(
        String webhookUrl,
        String authHeaderName,
        String authHeaderValue,
        int connectTimeoutSeconds,
        int readTimeoutSeconds) {

    private static final Pattern HEADER_NAME = Pattern.compile(
            "[!#$%&'*+.^_`|~0-9A-Za-z-]+");

    public ActivepiecesResumeParserProperties {
        webhookUrl = blankToNull(webhookUrl);
        authHeaderName = authHeaderName == null || authHeaderName.isBlank()
                ? "Authorization"
                : authHeaderName.trim();
        authHeaderValue = blankToNull(authHeaderValue);

        if (webhookUrl != null) {
            URI webhook;
            try {
                webhook = URI.create(webhookUrl);
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "ACTIVEPIECES_RESUME_PARSER_WEBHOOK_URL must be a valid absolute URL",
                        exception);
            }
            if (( !"http".equalsIgnoreCase(webhook.getScheme())
                    && !"https".equalsIgnoreCase(webhook.getScheme()))
                    || webhook.getHost() == null
                    || webhook.getRawUserInfo() != null) {
                throw new IllegalArgumentException(
                        "ACTIVEPIECES_RESUME_PARSER_WEBHOOK_URL must be an HTTP(S) URL without user information");
            }
            if ("http".equalsIgnoreCase(webhook.getScheme())
                    && !isLoopbackHost(webhook.getHost())) {
                throw new IllegalArgumentException(
                        "ACTIVEPIECES_RESUME_PARSER_WEBHOOK_URL must use HTTPS except for loopback development URLs");
            }
            if (authHeaderValue == null) {
                throw new IllegalArgumentException(
                        "ACTIVEPIECES_RESUME_PARSER_AUTH_HEADER_VALUE is required when the parser webhook is configured");
            }
            if (!HEADER_NAME.matcher(authHeaderName).matches()
                    || "Content-Type".equalsIgnoreCase(authHeaderName)
                    || "Content-Length".equalsIgnoreCase(authHeaderName)) {
                throw new IllegalArgumentException(
                        "ACTIVEPIECES_RESUME_PARSER_AUTH_HEADER_NAME is invalid or reserved");
            }
        }

        if (connectTimeoutSeconds < 1 || connectTimeoutSeconds > 120) {
            throw new IllegalArgumentException(
                    "ACTIVEPIECES_CONNECT_TIMEOUT_SECONDS must be between 1 and 120");
        }
        if (readTimeoutSeconds < 1 || readTimeoutSeconds > 900) {
            throw new IllegalArgumentException(
                    "ACTIVEPIECES_READ_TIMEOUT_SECONDS must be between 1 and 900");
        }
    }

    public boolean enabled() {
        return webhookUrl != null;
    }

    @Override
    public String toString() {
        return "ActivepiecesResumeParserProperties[webhookUrl="
                + (enabled() ? "[configured]" : "[disabled]")
                + ", authHeaderName=" + authHeaderName
                + ", authHeaderValue=[REDACTED]"
                + ", connectTimeoutSeconds=" + connectTimeoutSeconds
                + ", readTimeoutSeconds=" + readTimeoutSeconds + "]";
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static boolean isLoopbackHost(String host) {
        return "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host)
                || "[::1]".equals(host);
    }
}
