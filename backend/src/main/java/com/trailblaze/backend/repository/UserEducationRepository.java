
// UserEducationRepository.java
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserEducation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserEducationRepository
        extends JpaRepository<UserEducation, UUID> {

    List<UserEducation> findAllByUserUserIdOrderByStartDateDesc(UUID userId);

    Optional<UserEducation> findByEducationIdAndUserUserId(
            UUID educationId, UUID userId);
}
