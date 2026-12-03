
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserProfileRepository
        extends JpaRepository<UserProfile, UUID> {

    Optional<UserProfile> findByUserUserId(UUID userId);

    boolean existsByUserUserId(UUID userId);
}
