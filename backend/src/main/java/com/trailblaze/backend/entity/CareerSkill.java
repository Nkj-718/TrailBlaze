
package com.trailblaze.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "career_skills",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_career_skills_role_skill",
        columnNames = {"career_role_id", "skill_id"}
    )
)
public class CareerSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "career_skill_id", updatable = false, nullable = false)
    private UUID careerSkillId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "career_role_id", nullable = false)
    private CareerRole careerRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false, length = 20)
    private String importance;

    @Column(nullable = false, precision = 4, scale = 3)
    private BigDecimal weight = BigDecimal.ONE;

    @Column(columnDefinition = "TEXT")
    private String rationale;

    @Column(name = "created_at", nullable = false, updatable = false,
            insertable = false)
    private Instant createdAt;

    public CareerSkill() {}

    public UUID getCareerSkillId() { return careerSkillId; }
    public CareerRole getCareerRole() { return careerRole; }
    public void setCareerRole(CareerRole careerRole) { this.careerRole = careerRole; }
    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }
    public String getImportance() { return importance; }
    public void setImportance(String importance) { this.importance = importance; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public Instant getCreatedAt() { return createdAt; }
}
