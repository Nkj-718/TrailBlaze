
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserSkillRepository extends JpaRepository<UserSkill, UUID> {

    List<UserSkill> findAllByUserUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<UserSkill> findByUserSkillIdAndUserUserId(
            UUID userSkillId,
            UUID userId
    );

    boolean existsByUserUserIdAndSkillSkillId(
            UUID userId,
            UUID skillId
    );
}
