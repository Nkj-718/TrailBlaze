
package com.trailblaze.backend.repository;

import com.trailblaze.backend.entity.CareerSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CareerSkillRepository extends JpaRepository<CareerSkill, UUID> {

    List<CareerSkill> findByCareerRoleCareerRoleId(UUID careerRoleId);

    List<CareerSkill> findBySkillSkillId(UUID skillId);
}
