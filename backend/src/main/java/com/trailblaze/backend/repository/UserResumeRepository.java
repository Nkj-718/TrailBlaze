
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.UserResume;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE user_resumes
            SET status = 'PROCESSING', updated_at = CURRENT_TIMESTAMP
            WHERE resume_id = :resumeId
              AND user_id = :userId
              AND file_type = 'PDF'
              AND status IN ('UPLOADED', 'FAILED')
            """, nativeQuery = true)
    int claimForParsing(
            @Param("resumeId") UUID resumeId,
            @Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select resume from UserResume resume where resume.resumeId = :resumeId")
    Optional<UserResume> findByResumeIdForUpdate(@Param("resumeId") UUID resumeId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE user_resumes
            SET status = 'FAILED', updated_at = CURRENT_TIMESTAMP
            WHERE resume_id = :resumeId AND status = 'PROCESSING'
            """, nativeQuery = true)
    int markParsingFailed(@Param("resumeId") UUID resumeId);
}
