
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.CareerRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CareerRoleRepository extends JpaRepository<CareerRole, UUID> {

    @Query("""
        SELECT c FROM CareerRole c
        WHERE c.active = true
        AND (:category IS NULL OR LOWER(c.category) = LOWER(:category))
        AND (:search IS NULL OR
             LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
             LOWER(COALESCE(c.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<CareerRole> searchActive(
            @Param("search") String search,
            @Param("category") String category,
            Pageable pageable
    );

    Optional<CareerRole> findBySlugAndActiveTrue(String slug);
}
