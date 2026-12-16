
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SkillRepository extends JpaRepository<Skill, UUID> {

    @Query("""
        SELECT s FROM Skill s
        WHERE s.active = true
        AND (:category IS NULL OR LOWER(s.category) = LOWER(:category))
        AND (:search IS NULL OR
             LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
             LOWER(COALESCE(s.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Skill> searchActive(
            @Param("search") String search,
            @Param("category") String category,
            Pageable pageable
    );

    Optional<Skill> findBySlugAndActiveTrue(String slug);
}
