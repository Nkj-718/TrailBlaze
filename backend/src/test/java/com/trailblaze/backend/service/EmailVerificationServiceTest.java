
package com.trailblaze.backend.service;

import com.trailblaze.backend.entity.EmailVerificationToken;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.exception.InvalidVerificationTokenException;
import com.trailblaze.backend.repository.EmailVerificationTokenRepository;
import com.trailblaze.backend.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    @Mock
    private EmailVerificationTokenRepository tokenRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmailVerificationService verificationService;

    private User user;

    @BeforeEach
    void setUp() {
        user = mock(User.class);
      }

    @Test
    void shouldGenerateAndStoreHashedVerificationToken() {
        when(user.getUserId()).thenReturn(UUID.randomUUID());
        
        when(tokenRepository
                .findAllByUserUserIdAndUsedAtIsNullAndRevokedAtIsNull(
                        user.getUserId()))
                .thenReturn(List.of());

        String rawToken =
                verificationService.createVerificationToken(user);

        ArgumentCaptor<EmailVerificationToken> captor =
                ArgumentCaptor.forClass(EmailVerificationToken.class);

        verify(tokenRepository).save(captor.capture());

        EmailVerificationToken savedToken = captor.getValue();

        assertNotNull(rawToken);
        assertFalse(rawToken.isBlank());
        assertNotEquals(rawToken, savedToken.getTokenHash());

        assertEquals(44, savedToken.getTokenHash().length());
        assertEquals(user, savedToken.getUser());

        assertTrue(savedToken.getExpiresAt().isAfter(Instant.now()));
        assertTrue(
                savedToken.getExpiresAt().isBefore(
                        Instant.now().plus(25, ChronoUnit.HOURS)
                )
        );
    }

    @Test
    void shouldVerifyEmailWithValidToken() throws Exception {

        String rawToken = "valid-test-token";

        EmailVerificationToken token =
                new EmailVerificationToken();

        token.setUser(user);
        token.setExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
        token.setTokenHash(hashToken(rawToken));

        when(tokenRepository
                .findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(
                        hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        verificationService.verifyEmail(rawToken);

        assertNotNull(token.getUsedAt());

        verify(user).setEmailVerified(true);
        verify(userRepository).save(user);
        verify(tokenRepository).save(token);
    }

    @Test
    void shouldRejectExpiredToken() throws Exception {

        String rawToken = "expired-test-token";

        EmailVerificationToken token =
                new EmailVerificationToken();

        token.setUser(user);
        token.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        token.setTokenHash(hashToken(rawToken));

        when(tokenRepository
                .findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(
                        hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        assertThrows(
                InvalidVerificationTokenException.class,
                () -> verificationService.verifyEmail(rawToken)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectUnknownToken() throws Exception {

        String rawToken = "unknown-test-token";

        when(tokenRepository
                .findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(
                        hashToken(rawToken)))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidVerificationTokenException.class,
                () -> verificationService.verifyEmail(rawToken)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    private String hashToken(String rawToken) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
                rawToken.getBytes(StandardCharsets.UTF_8)
        );

        return Base64.getEncoder().encodeToString(hash);
    }
}
