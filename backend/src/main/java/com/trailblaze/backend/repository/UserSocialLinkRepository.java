
// UserSocialLinkRepository.java
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserSocialLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserSocialLinkRepository
        extends JpaRepository<UserSocialLink, UUID> {

    List<UserSocialLink> findAllByUserUserIdOrderByPlatformAsc(UUID userId);

    boolean existsByUserUserIdAndPlatform(UUID userId, String platform);

    boolean existsByUserUserIdAndPlatformAndSocialLinkIdNot(
        UUID userId,
        String platform,
        UUID socialLinkId
    );

    Optional<UserSocialLink> findBySocialLinkIdAndUserUserId(
            UUID linkId, UUID userId);
}
