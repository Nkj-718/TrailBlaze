
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.AddUserSkillRequest;
import com.trailblaze.backend.dto.profile.UpdateUserSkillRequest;
import com.trailblaze.backend.dto.profile.UserSkillResponse;
import com.trailblaze.backend.entity.Skill;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserSkill;
import com.trailblaze.backend.repository.SkillRepository;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.repository.UserSkillRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserSkillService {

    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public UserSkillService(
            UserSkillRepository userSkillRepository,
            UserRepository userRepository,
            SkillRepository skillRepository) {
        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public List<UserSkillResponse> getAll(UUID userId) {
        return userSkillRepository
                .findAllByUserUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public UserSkillResponse create(
            UUID userId,
            AddUserSkillRequest request) {

        if (userSkillRepository.existsByUserUserIdAndSkillSkillId(
                userId, request.skillId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already added this skill");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Skill skill = skillRepository.findById(request.skillId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Skill not found"));

        if (!skill.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This skill is currently inactive");
        }

        UserSkill userSkill = new UserSkill();
        userSkill.setUser(user);
        userSkill.setSkill(skill);

        applyRequest(userSkill, request);

        return toResponse(userSkillRepository.save(userSkill));
    }

    public UserSkillResponse update(
            UUID userId,
            UUID userSkillId,
            UpdateUserSkillRequest request) {

        UserSkill userSkill = userSkillRepository
                .findByUserSkillIdAndUserUserId(userSkillId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User skill not found"));

        applyRequest(userSkill, request);

        return toResponse(userSkillRepository.save(userSkill));
    }

    public void delete(UUID userId, UUID userSkillId) {
        UserSkill userSkill = userSkillRepository
                .findByUserSkillIdAndUserUserId(userSkillId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User skill not found"));

        userSkillRepository.delete(userSkill);
    }

    private void applyRequest(
            UserSkill userSkill,
            AddUserSkillRequest request) {

        userSkill.setProficiencyLevel(request.proficiencyLevel());
        userSkill.setEvidenceSource(
                request.evidenceSource() == null
                        ? "SELF_REPORTED"
                        : request.evidenceSource()
        );
        userSkill.setYearsExperience(request.yearsExperience());
        userSkill.setLastUsedOn(request.lastUsedOn());
        userSkill.setEvidenceDescription(
                clean(request.evidenceDescription())
        );
    }

    private void applyRequest(
            UserSkill userSkill,
            UpdateUserSkillRequest request) {

        userSkill.setProficiencyLevel(request.proficiencyLevel());
        userSkill.setEvidenceSource(
                request.evidenceSource() == null
                        ? "SELF_REPORTED"
                        : request.evidenceSource()
        );
        userSkill.setYearsExperience(request.yearsExperience());
        userSkill.setLastUsedOn(request.lastUsedOn());
        userSkill.setEvidenceDescription(
                clean(request.evidenceDescription())
        );
    }

    private UserSkillResponse toResponse(UserSkill userSkill) {
        Skill skill = userSkill.getSkill();

        return new UserSkillResponse(
                userSkill.getUserSkillId(),
                skill.getSkillId(),
                skill.getName(),
                skill.getSlug(),
                skill.getCategory(),
                userSkill.getProficiencyLevel(),
                userSkill.getEvidenceSource(),
                userSkill.getYearsExperience(),
                userSkill.getLastUsedOn(),
                userSkill.getEvidenceDescription(),
                userSkill.isVerified(),
                userSkill.getCreatedAt(),
                userSkill.getUpdatedAt()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}
