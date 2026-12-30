
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserResume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserResumeRepository extends JpaRepository<UserResume, UUID> {

    List<UserResume> findAllByUserUserIdOrderByUploadedAtDesc(UUID userId);

    Optional<UserResume> findByResumeIdAndUserUserId(
            UUID resumeId,
            UUID userId
    );

    boolean existsByUserUserIdAndPrimaryTrue(UUID userId);
}
