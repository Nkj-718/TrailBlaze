
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.RefreshToken;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByTokenFamily(UUID tokenFamily);

    List<RefreshToken> findAllByUserUserId(UUID userId);
}
