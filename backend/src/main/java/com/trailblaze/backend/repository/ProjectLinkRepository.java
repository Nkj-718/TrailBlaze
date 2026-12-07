
// ProjectLinkRepository.java
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.ProjectLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectLinkRepository
        extends JpaRepository<ProjectLink, UUID> {

    List<ProjectLink> findAllByProjectProjectId(UUID projectId);

    void deleteAllByProjectProjectId(UUID projectId);
    
    Optional<ProjectLink> findByProjectLinkIdAndProjectProjectId(
            UUID linkId, UUID projectId);
}
