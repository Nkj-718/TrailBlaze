package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.config.ResumeSignedUrlProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SignedResumeUrlServiceTest {

    private static final String SECRET = "test-only-signing-secret-at-least-32-bytes";

    @Test
    void validTokenIsScopedToResumeAndParserFileEndpoint() {
        UUID resumeId = UUID.randomUUID();
        SignedResumeUrlService service = serviceAt(Instant.parse("2026-01-01T00:00:00Z"));

        SignedResumeUrlService.SignedResumeAccess access =
                service.createParserAccess(resumeId);
        String token = tokenFrom(access.url());

        assertEquals(access.expiresAt(), service.validateParserAccess(token, resumeId));
        assertThrows(ResponseStatusException.class,
                () -> service.validateParserAccess(token, UUID.randomUUID()));
        assertThrows(ResponseStatusException.class,
                () -> service.validate(token, resumeId,
                        "GET /api/public/resumes/" + resumeId + "/other"));
    }

    @Test
    void expiredTokenIsRejected() {
        UUID resumeId = UUID.randomUUID();
        SignedResumeUrlService issuer = serviceAt(Instant.parse("2026-01-01T00:00:00Z"));
        String token = tokenFrom(issuer.createParserAccess(resumeId).url());
        SignedResumeUrlService expiredValidator =
                serviceAt(Instant.parse("2026-01-01T00:05:00Z"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> expiredValidator.validateParserAccess(token, resumeId));

        assertEquals(410, exception.getStatusCode().value());
    }

    @Test
    void tamperedTokenIsRejected() {
        UUID resumeId = UUID.randomUUID();
        SignedResumeUrlService service = serviceAt(Instant.parse("2026-01-01T00:00:00Z"));
        String token = tokenFrom(service.createParserAccess(resumeId).url());
        char replacement = token.charAt(token.length() - 1) == 'A' ? 'B' : 'A';
        String tampered = token.substring(0, token.length() - 1) + replacement;

        assertThrows(ResponseStatusException.class,
                () -> service.validateParserAccess(tampered, resumeId));
    }

    private SignedResumeUrlService serviceAt(Instant now) {
        ResumeSignedUrlProperties properties = new ResumeSignedUrlProperties(
                "https://trailblaze.example", SECRET, 300);
        return new SignedResumeUrlService(
                properties, Clock.fixed(now, ZoneOffset.UTC));
    }

    private String tokenFrom(String url) {
        String query = URI.create(url).getRawQuery();
        return query.substring("token=".length());
    }
}
