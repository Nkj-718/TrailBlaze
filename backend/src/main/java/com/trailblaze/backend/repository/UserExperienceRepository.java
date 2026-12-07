
// UserExperienceRepository.java
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserExperienceRepository
        extends JpaRepository<UserExperience, UUID> {

    List<UserExperience> findAllByUserUserIdOrderByStartDateDesc(UUID userId);

    Optional<UserExperience> findByExperienceIdAndUserUserId(
            UUID experienceId, UUID userId);
}
