
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.ExperienceRequest;
import com.trailblaze.backend.dto.profile.ExperienceResponse;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserExperience;
import com.trailblaze.backend.repository.UserExperienceRepository;
import com.trailblaze.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserExperienceService {

    private final UserExperienceRepository experienceRepository;
    private final UserRepository userRepository;

    public UserExperienceService(
            UserExperienceRepository experienceRepository,
            UserRepository userRepository) {
        this.experienceRepository = experienceRepository;
        this.userRepository = userRepository;
    }

    public ExperienceResponse create(UUID userId, ExperienceRequest request) {
        validateDates(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        UserExperience experience = new UserExperience();
        experience.setUser(user);
        applyRequest(experience, request);

        return toResponse(experienceRepository.save(experience));
    }

    @Transactional(readOnly = true)
    public List<ExperienceResponse> getAll(UUID userId) {
        return experienceRepository
                .findAllByUserUserIdOrderByStartDateDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ExperienceResponse update(
            UUID userId, UUID experienceId, ExperienceRequest request) {

        validateDates(request);

        UserExperience experience = experienceRepository
                .findByExperienceIdAndUserUserId(experienceId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Experience entry not found"));

        applyRequest(experience, request);

        return toResponse(experienceRepository.save(experience));
    }

    public void delete(UUID userId, UUID experienceId) {
        UserExperience experience = experienceRepository
                .findByExperienceIdAndUserUserId(experienceId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Experience entry not found"));

        experienceRepository.delete(experience);
    }

    private void validateDates(ExperienceRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Experience end date cannot be before start date");
        }

        if (request.currentlyWorking() && request.endDate() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current employment cannot have an end date");
        }
    }

    private void applyRequest(
            UserExperience experience, ExperienceRequest request) {

        experience.setOrganization(request.organization().trim());
        experience.setRole(request.role().trim());
        experience.setEmploymentType(clean(request.employmentType()));
        experience.setLocation(clean(request.location()));
        experience.setStartDate(request.startDate());
        experience.setEndDate(request.currentlyWorking()
                ? null : request.endDate());
        experience.setCurrentlyWorking(request.currentlyWorking());
        experience.setDescription(clean(request.description()));
    }

    private ExperienceResponse toResponse(UserExperience experience) {
        return new ExperienceResponse(
                experience.getExperienceId(),
                experience.getOrganization(),
                experience.getRole(),
                experience.getEmploymentType(),
                experience.getLocation(),
                experience.getStartDate(),
                experience.getEndDate(),
                experience.isCurrentlyWorking(),
                experience.getDescription(),
                experience.getCreatedAt(),
                experience.getUpdatedAt()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
