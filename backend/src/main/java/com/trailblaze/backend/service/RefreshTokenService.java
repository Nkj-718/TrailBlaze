
package com.trailblaze.backend.service;

import com.trailblaze.backend.entity.RefreshToken;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.repository.RefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpiration;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    @Transactional
    public String createRefreshToken(User user) {

        // Generate 32 cryptographically secure random bytes
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        // Convert the bytes into a URL-safe token
        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash
        String tokenHash = hashToken(rawToken);

        Instant expiration = Instant.now()
                .plusMillis(refreshTokenExpiration);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setTokenFamily(UUID.randomUUID());
        refreshToken.setExpiresAt(expiration);

        refreshTokenRepository.save(refreshToken);

        // Return the original token to the caller
        return rawToken;
    }

    @Transactional(readOnly = true)
    public Optional<RefreshToken> findByRawToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        return refreshTokenRepository.findByTokenHash(tokenHash);
    }

    public boolean isTokenUsable(RefreshToken token) {

        return token.getRevokedAt() == null
                && token.getExpiresAt().isAfter(Instant.now());
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    public long getRefreshTokenExpirationSeconds() {
        return refreshTokenExpiration / 1000;
    }

    @Transactional
    public RefreshResult rotateRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return RefreshResult.invalid();
        }

        String tokenHash = hashToken(rawToken);

        Optional<RefreshToken> tokenOptional =
                refreshTokenRepository.findByTokenHashForUpdate(tokenHash);

        if (tokenOptional.isEmpty()) {
            return RefreshResult.invalid();
        }

        RefreshToken oldToken = tokenOptional.get();

        // A revoked token being presented again indicates possible token theft.
        if (oldToken.getRevokedAt() != null) {

            revokeTokenFamily(oldToken.getTokenFamily());

            return RefreshResult.reuseDetected();
        }

        // Expired tokens cannot be refreshed.
        if (!oldToken.getExpiresAt().isAfter(Instant.now())) {
            oldToken.setRevokedAt(Instant.now());
            refreshTokenRepository.save(oldToken);

            return RefreshResult.invalid();
        }

        User user = oldToken.getUser();

        // Inactive accounts must not receive new tokens.
        if (user.getAccountStatus()
                != com.trailblaze.backend.enums.AccountStatus.ACTIVE) {

            oldToken.setRevokedAt(Instant.now());
            refreshTokenRepository.save(oldToken);

            return RefreshResult.invalid();
        }

        // Generate a replacement token in the SAME family.
        String replacementRawToken = generateRawToken();

        RefreshToken replacement = new RefreshToken();

        replacement.setUser(user);
        replacement.setTokenHash(hashToken(replacementRawToken));
        replacement.setTokenFamily(oldToken.getTokenFamily());
        replacement.setExpiresAt(
                Instant.now().plusMillis(refreshTokenExpiration)
        );

        refreshTokenRepository.save(replacement);

        // Revoke the old token and link it to its replacement.
        oldToken.setRevokedAt(Instant.now());
        oldToken.setReplacedBy(replacement);

        refreshTokenRepository.save(oldToken);

        return RefreshResult.success(user, replacementRawToken);
    }

    private void revokeTokenFamily(UUID tokenFamily) {

        List<RefreshToken> familyTokens =
                refreshTokenRepository.findAllByTokenFamilyForUpdate(tokenFamily);

        Instant now = Instant.now();

        for (RefreshToken token : familyTokens) {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(now);
            }
        }

        refreshTokenRepository.saveAll(familyTokens);
    }

    private String generateRawToken() {

        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {
    
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
    
        String tokenHash = hashToken(rawToken);
    
        Optional<RefreshToken> tokenOptional =
                refreshTokenRepository.findByTokenHashForUpdate(tokenHash);
    
        if (tokenOptional.isEmpty()) {
            return;
        }
    
        RefreshToken token = tokenOptional.get();
    
        if (token.getRevokedAt() == null) {
            token.setRevokedAt(Instant.now());
            refreshTokenRepository.save(token);
        }
    }
}
