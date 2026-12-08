
package com.trailblaze.backend.service;

import com.trailblaze.backend.entity.EmailVerificationToken;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.exception.InvalidVerificationTokenException;
import com.trailblaze.backend.repository.EmailVerificationTokenRepository;
import com.trailblaze.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

@Service
public class EmailVerificationService {

    private static final long TOKEN_EXPIRATION_HOURS = 24;
    private static final int TOKEN_BYTE_LENGTH = 32;

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            EmailVerificationTokenRepository tokenRepository,
            UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public String createVerificationToken(User user) {

        // Revoke all previous unused tokens for this user.
        List<EmailVerificationToken> existingTokens =
                tokenRepository.findAllByUserUserIdAndUsedAtIsNullAndRevokedAtIsNull(
                        user.getUserId()
                );

        Instant now = Instant.now();

        for (EmailVerificationToken existingToken : existingTokens) {
            existingToken.setRevokedAt(now);
        }

        tokenRepository.saveAllAndFlush(existingTokens);

        // Generate a cryptographically secure random token.
        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash.
        EmailVerificationToken verificationToken =
                new EmailVerificationToken();

        verificationToken.setUser(user);
        verificationToken.setTokenHash(hashToken(rawToken));
        verificationToken.setExpiresAt(
                now.plus(TOKEN_EXPIRATION_HOURS, ChronoUnit.HOURS)
        );

        tokenRepository.save(verificationToken);

        // Return the raw token for email delivery.
        return rawToken;
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidVerificationTokenException(
                    "Invalid or expired verification link."
            );
        }

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken verificationToken = tokenRepository
                .findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(tokenHash)
                .orElseThrow(() -> new InvalidVerificationTokenException(
                        "Invalid or expired verification link."
                ));

        Instant now = Instant.now();

        if (!verificationToken.getExpiresAt().isAfter(now)) {
            throw new InvalidVerificationTokenException(
                    "Invalid or expired verification link."
            );
        }

        // Mark the token as consumed.
        verificationToken.setUsedAt(now);
        tokenRepository.save(verificationToken);

        // Verify the associated user's email.
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable.",
                    exception
            );
        }
    }
}
