
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.EducationRequest;
import com.trailblaze.backend.dto.profile.EducationResponse;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserEducation;
import com.trailblaze.backend.repository.UserEducationRepository;
import com.trailblaze.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserEducationService {

    private final UserEducationRepository educationRepository;
    private final UserRepository userRepository;

    public UserEducationService(
            UserEducationRepository educationRepository,
            UserRepository userRepository) {
        this.educationRepository = educationRepository;
        this.userRepository = userRepository;
    }

    public EducationResponse create(UUID userId, EducationRequest request) {
        validateDates(request);

        User user = getUser(userId);
        UserEducation education = new UserEducation();

        education.setUser(user);
        applyRequest(education, request);

        return toResponse(educationRepository.save(education));
    }

    @Transactional(readOnly = true)
    public List<EducationResponse> getAll(UUID userId) {
        return educationRepository
                .findAllByUserUserIdOrderByStartDateDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EducationResponse update(
            UUID userId, UUID educationId, EducationRequest request) {

        validateDates(request);

        UserEducation education = educationRepository
                .findByEducationIdAndUserUserId(educationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Education entry not found"));

        applyRequest(education, request);

        return toResponse(educationRepository.save(education));
    }

    public void delete(UUID userId, UUID educationId) {
        UserEducation education = educationRepository
                .findByEducationIdAndUserUserId(educationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Education entry not found"));

        educationRepository.delete(education);
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private void validateDates(EducationRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Education end date cannot be before start date");
        }

        if (request.currentlyStudying() && request.endDate() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current education cannot have an end date");
        }
    }

    private void applyRequest(
            UserEducation education, EducationRequest request) {

        education.setInstitution(request.institution().trim());
        education.setQualification(request.qualification().trim());
        education.setFieldOfStudy(clean(request.fieldOfStudy()));
        education.setStartDate(request.startDate());
        education.setEndDate(request.currentlyStudying()
                ? null : request.endDate());
        education.setCurrentlyStudying(request.currentlyStudying());
        education.setGrade(clean(request.grade()));
        education.setDescription(clean(request.description()));
    }

    private EducationResponse toResponse(UserEducation education) {
        return new EducationResponse(
                education.getEducationId(),
                education.getInstitution(),
                education.getQualification(),
                education.getFieldOfStudy(),
                education.getStartDate(),
                education.getEndDate(),
                education.isCurrentlyStudying(),
                education.getGrade(),
                education.getDescription(),
                education.getCreatedAt(),
                education.getUpdatedAt()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
