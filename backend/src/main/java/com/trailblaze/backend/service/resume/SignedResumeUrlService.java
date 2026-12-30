package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.config.ResumeSignedUrlProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.springframework.http.HttpStatus.GONE;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class SignedResumeUrlService {

    private static final String TOKEN_VERSION = "v1";
    private static final String PARSER_FILE_AUDIENCE = "GET /api/public/resumes/%s/file";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private final ResumeSignedUrlProperties properties;
    private final Clock clock;
    private final SecretKeySpec signingKey;

    @Autowired
    public SignedResumeUrlService(ResumeSignedUrlProperties properties) {
        this(properties, Clock.systemUTC());
    }

    SignedResumeUrlService(ResumeSignedUrlProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.signingKey = new SecretKeySpec(
                properties.signingSecret().getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");
    }

    public SignedResumeAccess createParserAccess(UUID resumeId) {
        Instant expiresAt = Instant.ofEpochSecond(
                Instant.now(clock).plusSeconds(properties.ttlSeconds()).getEpochSecond());
        String audience = parserFileAudience(resumeId);
        String payload = resumeId + "\n" + expiresAt.getEpochSecond() + "\n" + audience;
        String encodedPayload = ENCODER.encodeToString(
                payload.getBytes(StandardCharsets.UTF_8));
        String signedValue = TOKEN_VERSION + "." + encodedPayload;
        String token = signedValue + "." + ENCODER.encodeToString(sign(signedValue));

        String path = "/api/public/resumes/" + resumeId + "/file";
        String baseUrl = properties.publicBackendUrl();
        String url = baseUrl + path + "?token=" + token;

        return new SignedResumeAccess(url, expiresAt);
    }

    public Instant validateParserAccess(String token, UUID requestedResumeId) {
        return validate(token, requestedResumeId, parserFileAudience(requestedResumeId));
    }

    Instant validate(String token, UUID requestedResumeId, String expectedAudience) {
        if (token == null || token.isBlank() || token.length() > 2048) {
            throw invalidToken();
        }

        String[] parts = token.split("\\.", -1);
        if (parts.length != 3 || !TOKEN_VERSION.equals(parts[0])
                || parts[1].isEmpty() || parts[2].isEmpty()) {
            throw invalidToken();
        }

        try {
            byte[] payloadBytes = DECODER.decode(parts[1]);
            byte[] providedSignature = DECODER.decode(parts[2]);
            if (!ENCODER.encodeToString(payloadBytes).equals(parts[1])
                    || !ENCODER.encodeToString(providedSignature).equals(parts[2])) {
                throw invalidToken();
            }

            String signedValue = parts[0] + "." + parts[1];
            if (!MessageDigest.isEqual(sign(signedValue), providedSignature)) {
                throw invalidToken();
            }

            String payload = new String(payloadBytes, StandardCharsets.UTF_8);
            String[] fields = payload.split("\\n", -1);
            if (fields.length != 3) {
                throw invalidToken();
            }

            UUID payloadResumeId = UUID.fromString(fields[0]);
            long expiryEpochSeconds = Long.parseLong(fields[1]);
            if (!payloadResumeId.equals(requestedResumeId)
                    || !fields[2].equals(expectedAudience)) {
                throw invalidToken();
            }

            Instant expiresAt = Instant.ofEpochSecond(expiryEpochSeconds);
            if (!expiresAt.isAfter(Instant.now(clock))) {
                throw new ResponseStatusException(GONE, "Signed resume URL has expired");
            }
            return expiresAt;
        } catch (IllegalArgumentException | DateTimeException exception) {
            throw invalidToken();
        }
    }

    private byte[] sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(signingKey);
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to sign resume access token", exception);
        }
    }

    private String parserFileAudience(UUID resumeId) {
        return PARSER_FILE_AUDIENCE.formatted(resumeId);
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(UNAUTHORIZED, "Invalid signed resume URL");
    }

    public record SignedResumeAccess(String url, Instant expiresAt) {}
}
