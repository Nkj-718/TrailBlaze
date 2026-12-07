
// UserProjectRepository.java
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserProject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserProjectRepository
        extends JpaRepository<UserProject, UUID> {

    List<UserProject> findAllByUserUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<UserProject> findByProjectIdAndUserUserId(
            UUID projectId, UUID userId);
}
