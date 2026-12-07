
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken>
    findByTokenHashAndUsedAtIsNullAndRevokedAtIsNull(String tokenHash);

    List<EmailVerificationToken>
    findAllByUserUserIdAndUsedAtIsNullAndRevokedAtIsNull(UUID userId);
}
